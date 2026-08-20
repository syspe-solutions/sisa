package br.com.sisa.application.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import br.com.sisa.application.ports.out.PatientRepository;
import br.com.sisa.application.ports.out.ServiceTypeRepository;
import br.com.sisa.application.ports.out.VisitRepository;
import br.com.sisa.application.usecases.reception.CreateVisitUseCase;
import br.com.sisa.application.usecases.reception.FindVisitUseCase;
import br.com.sisa.application.usecases.reception.ListVisitsUseCase;
import br.com.sisa.application.usecases.reception.commands.CheckInVisitCommand;
import br.com.sisa.domain.patient.Patient;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.ServiceTypeNotFoundException;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.reception.VisitNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VisitService implements CreateVisitUseCase, FindVisitUseCase, ListVisitsUseCase {

    private static final int MAX_CALL_CODE_ATTEMPTS = 3;

    private final VisitRepository visitRepository;
    private final PatientRepository patientRepository;
    private final ServiceTypeRepository serviceTypeRepository;

    @Override
    public Visit create(CheckInVisitCommand command) {
        Patient patient = findOrRegisterPatient(command);
        ServiceType serviceType = serviceTypeRepository.findByCode(command.serviceTypeCode())
                .orElseThrow(() -> new ServiceTypeNotFoundException(command.serviceTypeCode()));

        LocalDateTime arrivedAt = LocalDateTime.now();
        return checkInWithRetry(patient.getId(), serviceType, arrivedAt, MAX_CALL_CODE_ATTEMPTS);
    }

    @Override
    public Visit findById(UUID id) {
        return visitRepository.findById(id)
                .orElseThrow(() -> new VisitNotFoundException(id));
    }

    @Override
    public List<Visit> list() {
        return visitRepository.findAll();
    }

    private Patient findOrRegisterPatient(CheckInVisitCommand command) {
        return patientRepository.findByCpf(command.cpf())
                .orElseGet(() -> patientRepository.save(
                        Patient.register(command.cpf(), command.patientName(), command.age(), command.sex())));
    }

    private Visit checkInWithRetry(UUID patientId, ServiceType serviceType, LocalDateTime arrivedAt,
            int remainingAttempts) {
        String callCode = buildCallCode(serviceType, arrivedAt);
        Visit visit = Visit.checkIn(patientId, serviceType.id(), callCode, arrivedAt);
        try {
            return visitRepository.save(visit);
        } catch (DataIntegrityViolationException duplicateCallCode) {
            if (remainingAttempts <= 1) {
                throw duplicateCallCode;
            }
            return checkInWithRetry(patientId, serviceType, arrivedAt, remainingAttempts - 1);
        }
    }

    private String buildCallCode(ServiceType serviceType, LocalDateTime arrivedAt) {
        int sequenceNumber = visitRepository.countByServiceTypeAndDate(serviceType.id(), arrivedAt.toLocalDate()) + 1;
        return serviceType.code() + String.format("%03d", sequenceNumber);
    }
}
