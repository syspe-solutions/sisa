package br.com.sisa.application.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import br.com.sisa.application.ports.out.CalledPanelPublisher;
import br.com.sisa.application.ports.out.EnvironmentRepository;
import br.com.sisa.application.ports.out.PatientRepository;
import br.com.sisa.application.ports.out.ServiceTypeRepository;
import br.com.sisa.application.ports.out.VisitMovementRepository;
import br.com.sisa.application.ports.out.VisitRepository;
import br.com.sisa.application.usecases.reception.CalledPanelList;
import br.com.sisa.application.usecases.reception.CalledPanelUseCase;
import br.com.sisa.application.usecases.reception.CreateVisitUseCase;
import br.com.sisa.application.usecases.reception.FindVisitUseCase;
import br.com.sisa.application.usecases.reception.ListVisitsUseCase;
import br.com.sisa.application.usecases.reception.VisitDetails;
import br.com.sisa.application.usecases.reception.commands.CheckInVisitCommand;
import br.com.sisa.domain.patient.Cpf;
import br.com.sisa.domain.patient.Patient;
import br.com.sisa.domain.reception.DuplicateCallCodeException;
import br.com.sisa.domain.reception.MovementType;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.ServiceTypeNotFoundException;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.reception.VisitMovement;
import br.com.sisa.domain.reception.VisitNotFoundException;
import br.com.sisa.domain.reception.VisitStatus;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VisitService
        implements CreateVisitUseCase, FindVisitUseCase, ListVisitsUseCase, CalledPanelUseCase {

    private static final int CALLED_PANEL_SIZE = 5;

    private final VisitRepository visitRepository;
    private final PatientRepository patientRepository;
    private final ServiceTypeRepository serviceTypeRepository;
    private final EnvironmentRepository environmentRepository;
    private final VisitMovementRepository visitMovementRepository;
    private final CalledPanelPublisher calledPanelPublisher;

    @Override
    public VisitDetails create(CheckInVisitCommand command) {
        Patient patient = findOrRegisterPatient(command);
        ServiceType serviceType = serviceTypeRepository.findByCode(command.serviceTypeCode())
                .orElseThrow(() -> new ServiceTypeNotFoundException(command.serviceTypeCode()));

        LocalDateTime arrivedAt = LocalDateTime.now();
        // A ticket taken at the totem is completed here, keeping its code and arrival time.
        Optional<Visit> ticket = issuedTicket(command.code(), arrivedAt.toLocalDate());
        Visit visit = ticket
                .map(issued -> issued.register(patient.getId(), serviceType.id()))
                .orElseGet(() -> Visit.checkIn(patient.getId(), serviceType.id(), command.code(), arrivedAt));
        try {
            visit = visitRepository.save(visit);
        } catch (DataIntegrityViolationException duplicateCallCode) {
            throw new DuplicateCallCodeException(command.code());
        }

        visitMovementRepository.save(ticket.isPresent()
                ? VisitMovement.of(visit.getId(), MovementType.REGISTERED, LocalDateTime.now())
                : VisitMovement.of(visit.getId(), MovementType.CHECKED_IN, visit.getArrivedAt()));
        calledPanelPublisher.publish(toCalledPanelList(visit, patient, serviceType));

        return toDetails(visit, patient);
    }

    @Override
    public VisitDetails findById(UUID id) {
        Visit visit = visitRepository.findById(id)
                .orElseThrow(() -> new VisitNotFoundException(id));
        return toDetails(visit, findPatientOrNull(visit.getPatientId()));
    }

    @Override
    public VisitDetails findByCallCode(String callCode) {
        // A ticket not registered yet has no patient, whether it is still just issued or was
        // already called up to the counter, so it is not a findable visit here.
        Visit visit = visitRepository.findByCallCodeAndDate(callCode, LocalDateTime.now().toLocalDate())
                .filter(found -> found.getPatientId() != null)
                .orElseThrow(() -> new VisitNotFoundException(callCode));
        return toDetails(visit, findPatient(visit.getPatientId()));
    }

    @Override
    public List<VisitDetails> list() {
        return visitRepository.findAll().stream()
                .map(visit -> toDetails(visit, findPatientOrNull(visit.getPatientId())))
                .toList();
    }

    @Override
    public List<CalledPanelList> panel() {
        // A ticket not yet called off the totem has nothing panel-worthy to show.
        return visitRepository.findMostRecent(CALLED_PANEL_SIZE).stream()
                .filter(visit -> visit.getStatus() != VisitStatus.ISSUED && visit.getStatus() != VisitStatus.FINISHED)
                .map(this::toCalledPanelList)
                .toList();
    }

    private Patient findOrRegisterPatient(CheckInVisitCommand command) {
        String cpf = Cpf.normalize(command.cpf());
        return patientRepository.findByCpf(cpf)
                .orElseGet(() -> patientRepository.save(
                        Patient.register(cpf, command.patientName(), command.age(), command.sex())));
    }

    private Optional<Visit> issuedTicket(String code, LocalDate date) {
        if (code == null) {
            return Optional.empty();
        }
        // Still unregistered, whether it was never called or was already called up to the
        // counter to collect the registration.
        return visitRepository.findByCallCodeAndDate(code, date)
                .filter(visit -> visit.getPatientId() == null);
    }

    private Patient findPatient(UUID patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalStateException("Patient referenced by visit not found: " + patientId));
    }

    private Patient findPatientOrNull(UUID patientId) {
        return patientId == null ? null : findPatient(patientId);
    }

    private ServiceType findServiceType(UUID serviceTypeId) {
        return serviceTypeRepository.findById(serviceTypeId)
                .orElseThrow(() -> new IllegalStateException(
                        "Service type referenced by visit not found: " + serviceTypeId));
    }

    private VisitDetails toDetails(Visit visit, Patient patient) {
        if (patient == null) {
            return new VisitDetails(visit, null, null, null);
        }
        return new VisitDetails(visit, patient.getPatientName(), patient.getAge(), patient.getSex());
    }

    private CalledPanelList toCalledPanelList(Visit visit) {
        Patient patient = findPatientOrNull(visit.getPatientId());
        ServiceType serviceType = findServiceType(visit.getServiceTypeId());
        return toCalledPanelList(visit, patient, serviceType);
    }

    private CalledPanelList toCalledPanelList(Visit visit, Patient patient, ServiceType serviceType) {
        String patientName = patient == null ? null : patient.getPatientName();
        return new CalledPanelList(visit.getCallCode(),
                CallEnvironments.roomOf(environmentRepository, visit, serviceType), patientName);
    }
}
