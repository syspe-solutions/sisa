package br.com.sisa.application.services;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import br.com.sisa.application.ports.out.EnvironmentRepository;
import br.com.sisa.application.ports.out.PatientRepository;
import br.com.sisa.application.ports.out.ServiceTypeRepository;
import br.com.sisa.application.ports.out.TriageRepository;
import br.com.sisa.application.ports.out.VisitRepository;
import br.com.sisa.application.usecases.environment.EnvironmentQueueUseCase;
import br.com.sisa.application.usecases.environment.QueuedVisit;
import br.com.sisa.domain.environment.Environment;
import br.com.sisa.domain.environment.EnvironmentNotFoundException;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.triage.TriageColor;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EnvironmentQueueService implements EnvironmentQueueUseCase {

    private final EnvironmentRepository environmentRepository;
    private final ServiceTypeRepository serviceTypeRepository;
    private final VisitRepository visitRepository;
    private final PatientRepository patientRepository;
    private final TriageRepository triageRepository;

    @Override
    public List<QueuedVisit> queue(UUID environmentId) {
        Environment environment = environmentRepository.findById(environmentId)
                .orElseThrow(() -> new EnvironmentNotFoundException(environmentId));

        return serviceTypeRepository.findAll().stream()
                .filter(serviceType -> environment.attends(serviceType.id()))
                .flatMap(serviceType -> visitRepository.findWaitingByServiceType(serviceType.id()).stream()
                        .filter(visit -> visit.isQueuedFor(environment.type()))
                        .map(visit -> toQueuedVisit(visit, serviceType)))
                .sorted(Comparator.comparing(QueuedVisit::riskColor,
                                Comparator.nullsLast(Comparator.comparingInt(TriageColor::ordinal)))
                        .thenComparing(QueuedVisit::arrivedAt))
                .toList();
    }

    private QueuedVisit toQueuedVisit(Visit visit, ServiceType serviceType) {
        String patientName = patientRepository.findById(visit.getPatientId())
                .map(patient -> patient.getPatientName())
                .orElse(null);
        TriageColor riskColor = triageRepository.findByVisitId(visit.getId())
                .map(triage -> triage.getRiskColor())
                .orElse(null);
        return new QueuedVisit(visit.getId(), visit.getCallCode(), serviceType.name(), patientName, riskColor,
                visit.getDestinationType(), visit.getArrivedAt());
    }
}
