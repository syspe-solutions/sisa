package br.com.sisa.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.sisa.application.ports.out.TriageRepository;
import br.com.sisa.application.usecases.triage.commands.CreateTriageCommand;
import br.com.sisa.domain.environment.EnvironmentType;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.reception.VisitStatus;
import br.com.sisa.domain.triage.Triage;
import br.com.sisa.domain.triage.TriageColor;
import br.com.sisa.domain.triage.TriageNotFoundException;
import br.com.sisa.testsupport.InMemoryVisitRepository;
import br.com.sisa.testsupport.InMemoryVisitMovementRepository;
import br.com.sisa.domain.reception.MovementType;

class TriageServiceTest {

    private final List<Triage> savedTriages = new ArrayList<>();

    private final TriageRepository inMemoryRepository = new TriageRepository() {
        @Override
        public Triage save(Triage triage) {
            savedTriages.add(triage);
            return triage;
        }

        @Override
        public Optional<Triage> findById(UUID id) {
            return savedTriages.stream().filter(triage -> triage.getId().equals(id)).findFirst();
        }

        @Override
        public Optional<Triage> findByVisitId(UUID visitId) {
            return savedTriages.stream().filter(triage -> triage.getVisitId().equals(visitId)).findFirst();
        }

        @Override
        public List<Triage> findAll() {
            return List.copyOf(savedTriages);
        }
    };

    private final InMemoryVisitRepository visitRepository = new InMemoryVisitRepository();

    private final InMemoryVisitMovementRepository movementRepository = new InMemoryVisitMovementRepository();

    private final TriageService triageService = new TriageService(inMemoryRepository, visitRepository, movementRepository);

    @Test
    void shouldCreateAndRetrieveATriage() {
        UUID visitId = UUID.randomUUID();
        CreateTriageCommand command = new CreateTriageCommand(
                visitId, "Dor abdominal intensa", TriageColor.ORANGE, "Dor Abdominal", "Enf. João", "123456");

        Triage created = triageService.create(command);

        assertThat(created.getId()).isNotNull();
        assertThat(triageService.findById(created.getId()).getVisitId()).isEqualTo(visitId);
        assertThat(triageService.list()).hasSize(1);
    }

    @Test
    void shouldThrowExceptionWhenTriageDoesNotExist() {
        assertThrows(TriageNotFoundException.class,
                () -> triageService.findById(UUID.randomUUID()));
    }

    @Test
    void shouldRouteAWaitingVisitToTheDoctorsQueueOnceClassified() {
        Visit visit = visitRepository.save(
                Visit.checkIn(UUID.randomUUID(), UUID.randomUUID(), "001", LocalDateTime.now()));

        triageService.create(new CreateTriageCommand(
                visit.getId(), "Dor", TriageColor.YELLOW, "Dor", "Enf. João", "123456"));

        Visit routed = visitRepository.findById(visit.getId()).orElseThrow();
        assertThat(routed.getStatus()).isEqualTo(VisitStatus.WAITING);
        assertThat(routed.getDestinationType()).isEqualTo(EnvironmentType.CONSULTATION_ROOM);
    }

    @Test
    void shouldSendBackToTheQueueAVisitTheNurseHadCalled() {
        Visit called = visitRepository.save(Visit.checkIn(UUID.randomUUID(), UUID.randomUUID(), "002",
                LocalDateTime.now()).call(LocalDateTime.now(), UUID.randomUUID()));

        triageService.create(new CreateTriageCommand(
                called.getId(), "Dor", TriageColor.GREEN, "Dor", "Enf. João", "123456"));

        Visit routed = visitRepository.findById(called.getId()).orElseThrow();
        assertThat(routed.getStatus()).isEqualTo(VisitStatus.WAITING);
        assertThat(routed.getCalledEnvironmentId()).isNull();
    }

    @Test
    void shouldLeaveAFinishedVisitAlone() {
        Visit finished = visitRepository.save(Visit.checkIn(UUID.randomUUID(), UUID.randomUUID(), "003",
                LocalDateTime.now()).call(LocalDateTime.now(), null).finish(LocalDateTime.now()));

        triageService.create(new CreateTriageCommand(
                finished.getId(), "Dor", TriageColor.GREEN, "Dor", "Enf. João", "123456"));

        assertThat(visitRepository.findById(finished.getId()).orElseThrow().getStatus())
                .isEqualTo(VisitStatus.FINISHED);
    }

    @Test
    void shouldRecordTheForwardToTheDoctor() {
        Visit visit = visitRepository.save(
                Visit.checkIn(UUID.randomUUID(), UUID.randomUUID(), "004", LocalDateTime.now()));

        triageService.create(new CreateTriageCommand(
                visit.getId(), "Dor", TriageColor.GREEN, "Dor", "Enf. João", "123456"));

        assertThat(movementRepository.findByVisitId(visit.getId())).singleElement().satisfies(movement -> {
            assertThat(movement.type()).isEqualTo(MovementType.FORWARDED);
            assertThat(movement.destinationType()).isEqualTo(EnvironmentType.CONSULTATION_ROOM);
        });
    }

    @Test
    void shouldFindTheTriageOfAVisit() {
        UUID visitId = UUID.randomUUID();
        Triage created = triageService.create(new CreateTriageCommand(
                visitId, "Dor", TriageColor.GREEN, "Dor", "Enf. João", "123456"));

        assertThat(triageService.findByVisitId(visitId).getId()).isEqualTo(created.getId());
    }

    @Test
    void shouldFailWhenTheVisitWasNotTriaged() {
        assertThrows(TriageNotFoundException.class, () -> triageService.findByVisitId(UUID.randomUUID()));
    }
}
