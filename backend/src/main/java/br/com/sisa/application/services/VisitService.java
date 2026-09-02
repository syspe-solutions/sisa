package br.com.sisa.application.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import br.com.sisa.application.ports.out.CalledPanelPublisher;
import br.com.sisa.application.ports.out.PatientRepository;
import br.com.sisa.application.ports.out.ServiceTypeRepository;
import br.com.sisa.application.ports.out.VisitRepository;
import br.com.sisa.application.usecases.reception.CalledPanelList;
import br.com.sisa.application.usecases.reception.CalledPanelUseCase;
import br.com.sisa.application.usecases.reception.CreateVisitUseCase;
import br.com.sisa.application.usecases.reception.FindVisitUseCase;
import br.com.sisa.application.usecases.reception.ListVisitsUseCase;
import br.com.sisa.application.usecases.reception.VisitDetails;
import br.com.sisa.application.usecases.reception.commands.CheckInVisitCommand;
import br.com.sisa.domain.patient.Patient;
import br.com.sisa.domain.reception.DuplicateCallCodeException;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.ServiceTypeNotFoundException;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.reception.VisitNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VisitService
        implements CreateVisitUseCase, FindVisitUseCase, ListVisitsUseCase, CalledPanelUseCase {

    private static final int CALLED_PANEL_SIZE = 5;

    private final VisitRepository visitRepository;
    private final PatientRepository patientRepository;
    private final ServiceTypeRepository serviceTypeRepository;
    private final CalledPanelPublisher calledPanelPublisher;

    @Override
    public VisitDetails create(CheckInVisitCommand command) {
        Patient patient = findOrRegisterPatient(command);
        ServiceType serviceType = serviceTypeRepository.findByCode(command.serviceTypeCode())
                .orElseThrow(() -> new ServiceTypeNotFoundException(command.serviceTypeCode()));

        LocalDateTime arrivedAt = LocalDateTime.now();
        Visit visit = Visit.checkIn(patient.getId(), serviceType.id(), command.code(), arrivedAt);
        try {
            visit = visitRepository.save(visit);
        } catch (DataIntegrityViolationException duplicateCallCode) {
            throw new DuplicateCallCodeException(command.code());
        }

        calledPanelPublisher.publish(toCalledPanelList(visit, patient, serviceType));

        return toDetails(visit, patient);
    }

    @Override
    public VisitDetails findById(UUID id) {
        Visit visit = visitRepository.findById(id)
                .orElseThrow(() -> new VisitNotFoundException(id));
        return toDetails(visit, findPatient(visit.getPatientId()));
    }

    @Override
    public VisitDetails findByCallCode(String callCode) {
        Visit visit = visitRepository.findByCallCodeAndDate(callCode, LocalDateTime.now().toLocalDate())
                .orElseThrow(() -> new VisitNotFoundException(callCode));
        return toDetails(visit, findPatient(visit.getPatientId()));
    }

    @Override
    public List<VisitDetails> list() {
        return visitRepository.findAll().stream()
                .map(visit -> toDetails(visit, findPatient(visit.getPatientId())))
                .toList();
    }

    @Override
    public List<CalledPanelList> panel() {
        return visitRepository.findMostRecent(CALLED_PANEL_SIZE).stream()
                .map(this::toCalledPanelList)
                .toList();
    }

    private Patient findOrRegisterPatient(CheckInVisitCommand command) {
        return patientRepository.findByCpf(command.cpf())
                .orElseGet(() -> patientRepository.save(
                        Patient.register(command.cpf(), command.patientName(), command.age(), command.sex())));
    }

    private Patient findPatient(UUID patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalStateException("Patient referenced by visit not found: " + patientId));
    }

    private ServiceType findServiceType(UUID serviceTypeId) {
        return serviceTypeRepository.findById(serviceTypeId)
                .orElseThrow(() -> new IllegalStateException(
                        "Service type referenced by visit not found: " + serviceTypeId));
    }

    private VisitDetails toDetails(Visit visit, Patient patient) {
        return new VisitDetails(visit, patient.getPatientName(), patient.getAge(), patient.getSex());
    }

    private CalledPanelList toCalledPanelList(Visit visit) {
        Patient patient = findPatient(visit.getPatientId());
        ServiceType serviceType = findServiceType(visit.getServiceTypeId());
        return toCalledPanelList(visit, patient, serviceType);
    }

    private CalledPanelList toCalledPanelList(Visit visit, Patient patient, ServiceType serviceType) {
        return new CalledPanelList(visit.getCallCode(), serviceType.name(), patient.getPatientName());
    }
}
