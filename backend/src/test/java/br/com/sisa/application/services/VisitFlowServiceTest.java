package br.com.sisa.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.sisa.application.usecases.reception.VisitDetails;
import br.com.sisa.domain.environment.EnvironmentType;
import br.com.sisa.domain.patient.Patient;
import br.com.sisa.domain.reception.InvalidVisitTransitionException;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.reception.VisitNotFoundException;
import br.com.sisa.domain.reception.VisitStatus;
import br.com.sisa.testsupport.InMemoryPatientRepository;
import br.com.sisa.testsupport.InMemoryVisitRepository;
import br.com.sisa.testsupport.InMemoryVisitMovementRepository;
import br.com.sisa.domain.reception.MovementType;
import br.com.sisa.domain.reception.VisitMovement;

class VisitFlowServiceTest {

    private final InMemoryVisitRepository visitRepository = new InMemoryVisitRepository();
    private final InMemoryPatientRepository patientRepository = new InMemoryPatientRepository();
    private final InMemoryVisitMovementRepository movementRepository = new InMemoryVisitMovementRepository();

    private final VisitFlowService service = new VisitFlowService(visitRepository, patientRepository, movementRepository);

    private Visit calledVisit() {
        Patient patient = patientRepository.save(Patient.register("111.111.111-11", "Maria", 30, "F"));
        return visitRepository.save(Visit.checkIn(patient.getId(), UUID.randomUUID(), "001", LocalDateTime.now())
                .call(LocalDateTime.now(), null));
    }

    @Test
    void shouldStartForwardAndFinishAVisit() {
        Visit visit = calledVisit();

        assertThat(service.startAttendance(visit.getId()).visit().getStatus()).isEqualTo(VisitStatus.IN_ATTENDANCE);

        VisitDetails forwarded = service.forward(visit.getId(), EnvironmentType.COLLECTION_ROOM);
        assertThat(forwarded.visit().getStatus()).isEqualTo(VisitStatus.WAITING);
        assertThat(forwarded.patientName()).isEqualTo("Maria");

        visitRepository.save(forwarded.visit().call(LocalDateTime.now(), null));
        assertThat(service.finish(visit.getId()).visit().getStatus()).isEqualTo(VisitStatus.FINISHED);
        assertThat(visitRepository.findById(visit.getId()).orElseThrow().getStatus()).isEqualTo(VisitStatus.FINISHED);
    }

    @Test
    void shouldRefuseAnInvalidTransition() {
        Visit visit = calledVisit();
        service.finish(visit.getId());

        assertThrows(InvalidVisitTransitionException.class, () -> service.startAttendance(visit.getId()));
    }

    @Test
    void shouldFailForAnUnknownVisit() {
        assertThrows(VisitNotFoundException.class, () -> service.finish(UUID.randomUUID()));
    }

    @Test
    void shouldRecordEveryStepOfTheFlow() {
        Visit visit = calledVisit();

        service.startAttendance(visit.getId());
        service.forward(visit.getId(), EnvironmentType.COLLECTION_ROOM);

        assertThat(movementRepository.findByVisitId(visit.getId()))
                .extracting(VisitMovement::type)
                .containsExactly(MovementType.ATTENDANCE_STARTED, MovementType.FORWARDED);
    }

    @Test
    void shouldNotRecordAStepThatWasRefused() {
        Visit visit = calledVisit();
        service.finish(visit.getId());

        assertThrows(InvalidVisitTransitionException.class, () -> service.startAttendance(visit.getId()));

        assertThat(movementRepository.findByVisitId(visit.getId())).hasSize(1);
    }
}
