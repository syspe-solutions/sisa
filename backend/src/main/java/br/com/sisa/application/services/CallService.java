package br.com.sisa.application.services;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import br.com.sisa.application.ports.out.CalledPanelPublisher;
import br.com.sisa.application.ports.out.EnvironmentRepository;
import br.com.sisa.application.ports.out.PatientRepository;
import br.com.sisa.application.ports.out.ServiceTypeRepository;
import br.com.sisa.application.ports.out.TriageRepository;
import br.com.sisa.application.ports.out.VisitMovementRepository;
import br.com.sisa.application.ports.out.VisitRepository;
import br.com.sisa.application.usecases.caller.CallUseCase;
import br.com.sisa.application.usecases.reception.CalledPanelList;
import br.com.sisa.domain.environment.Environment;
import br.com.sisa.domain.patient.Patient;
import br.com.sisa.domain.reception.NoCurrentCallException;
import br.com.sisa.domain.reception.NoPreviousCallException;
import br.com.sisa.domain.reception.NoWaitingVisitException;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.ServiceTypeNotFoundException;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.reception.VisitMovement;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CallService implements CallUseCase {

    private final VisitRepository visitRepository;
    private final PatientRepository patientRepository;
    private final ServiceTypeRepository serviceTypeRepository;
    private final TriageRepository triageRepository;
    private final EnvironmentRepository environmentRepository;
    private final VisitMovementRepository visitMovementRepository;
    private final CalledPanelPublisher calledPanelPublisher;

    @Override
    public CalledPanelList callCurrent(String serviceTypeCode) {
        ServiceType serviceType = findServiceType(serviceTypeCode);
        Visit currentVisit = mostRecentlyCalled(serviceType.id())
                .orElseThrow(() -> new NoCurrentCallException(serviceTypeCode));
        return publish(currentVisit, serviceType);
    }

    @Override
    public CalledPanelList callNext(String serviceTypeCode, UUID environmentId) {
        ServiceType serviceType = findServiceType(serviceTypeCode);
        Environment environment = CallEnvironments.requireCallable(environmentRepository, environmentId, serviceType);
        Visit nextVisit = nextWaitingVisit(serviceType.id(), environment)
                .orElseThrow(() -> new NoWaitingVisitException(serviceTypeCode));
        Visit calledVisit = visitRepository.save(nextVisit.call(LocalDateTime.now(), environment == null ? null : environment.id()));
        visitMovementRepository.save(VisitMovement.called(calledVisit.getId(), calledVisit.getCalledAt(),
                calledVisit.getCalledEnvironmentId()));
        return publish(calledVisit, serviceType);
    }

    @Override
    public CalledPanelList callPrevious(String serviceTypeCode) {
        ServiceType serviceType = findServiceType(serviceTypeCode);
        List<Visit> recentlyCalledVisits = visitRepository.findMostRecentCalledPatient(serviceType.id(), 2);
        if (recentlyCalledVisits.size() < 2) {
            throw new NoPreviousCallException(serviceTypeCode);
        }
        return publish(recentlyCalledVisits.get(1), serviceType);
    }

    private Optional<Visit> mostRecentlyCalled(UUID serviceTypeId) {
        return visitRepository.findMostRecentCalledPatient(serviceTypeId, 1).stream().findFirst();
    }

    // An environment only calls from its own queue: visits routed to another kind of environment wait.
    private Optional<Visit> nextWaitingVisit(UUID serviceTypeId, Environment environment) {
        return visitRepository.findWaitingByServiceType(serviceTypeId).stream()
                .filter(visit -> environment == null || visit.isQueuedFor(environment.type()))
                .min(Comparator.comparing(this::riskPriority).thenComparing(Visit::getArrivedAt));
    }

    private int riskPriority(Visit visit) {
        return triageRepository.findByVisitId(visit.getId())
                .map(triage -> triage.getRiskColor().ordinal())
                .orElse(Integer.MAX_VALUE);
    }

    private CalledPanelList publish(Visit visit, ServiceType serviceType) {
        Patient patient = findPatient(visit.getPatientId());
        CalledPanelList calledPanelEntry = new CalledPanelList(visit.getCallCode(),
                CallEnvironments.roomOf(environmentRepository, visit, serviceType), patient.getPatientName());
        calledPanelPublisher.publish(calledPanelEntry);
        return calledPanelEntry;
    }

    private Patient findPatient(UUID patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalStateException("Patient referenced by visit not found: " + patientId));
    }

    private ServiceType findServiceType(String serviceTypeCode) {
        return serviceTypeRepository.findByCode(serviceTypeCode)
                .orElseThrow(() -> new ServiceTypeNotFoundException(serviceTypeCode));
    }
}
