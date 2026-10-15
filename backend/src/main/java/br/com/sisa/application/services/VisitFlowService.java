package br.com.sisa.application.services;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.function.Function;

import org.springframework.stereotype.Service;

import br.com.sisa.application.ports.out.PatientRepository;
import br.com.sisa.application.ports.out.VisitMovementRepository;
import br.com.sisa.application.ports.out.VisitRepository;
import br.com.sisa.application.usecases.reception.VisitDetails;
import br.com.sisa.application.usecases.reception.VisitFlowUseCase;
import br.com.sisa.domain.environment.EnvironmentType;
import br.com.sisa.domain.patient.Patient;
import br.com.sisa.domain.reception.MovementType;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.reception.VisitMovement;
import br.com.sisa.domain.reception.VisitNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VisitFlowService implements VisitFlowUseCase {

    private final VisitRepository visitRepository;
    private final PatientRepository patientRepository;
    private final VisitMovementRepository visitMovementRepository;

    @Override
    public VisitDetails startAttendance(UUID visitId) {
        return save(find(visitId).startAttendance(),
                visit -> VisitMovement.of(visit.getId(), MovementType.ATTENDANCE_STARTED, LocalDateTime.now()));
    }

    @Override
    public VisitDetails forward(UUID visitId, EnvironmentType destination) {
        return save(find(visitId).forwardTo(destination),
                visit -> VisitMovement.forwarded(visit.getId(), LocalDateTime.now(), destination));
    }

    @Override
    public VisitDetails finish(UUID visitId) {
        return save(find(visitId).finish(LocalDateTime.now()),
                visit -> VisitMovement.of(visit.getId(), MovementType.FINISHED, visit.getFinishedAt()));
    }

    private Visit find(UUID visitId) {
        return visitRepository.findById(visitId).orElseThrow(() -> new VisitNotFoundException(visitId));
    }

    private VisitDetails save(Visit visit, Function<Visit, VisitMovement> movement) {
        Visit saved = visitRepository.save(visit);
        visitMovementRepository.save(movement.apply(saved));
        Patient patient = saved.getPatientId() == null ? null
                : patientRepository.findById(saved.getPatientId()).orElse(null);
        return patient == null ? new VisitDetails(saved, null, null, null)
                : new VisitDetails(saved, patient.getPatientName(), patient.getAge(), patient.getSex());
    }
}
