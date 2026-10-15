package br.com.sisa.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.sisa.application.usecases.reception.JourneyStep;
import br.com.sisa.domain.environment.Environment;
import br.com.sisa.domain.environment.EnvironmentType;
import br.com.sisa.domain.reception.MovementType;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.reception.VisitMovement;
import br.com.sisa.domain.reception.VisitNotFoundException;
import br.com.sisa.testsupport.InMemoryEnvironmentRepository;
import br.com.sisa.testsupport.InMemoryVisitMovementRepository;
import br.com.sisa.testsupport.InMemoryVisitRepository;

class VisitJourneyServiceTest {

    private final InMemoryVisitRepository visitRepository = new InMemoryVisitRepository();
    private final InMemoryVisitMovementRepository movementRepository = new InMemoryVisitMovementRepository();
    private final InMemoryEnvironmentRepository environmentRepository = new InMemoryEnvironmentRepository();

    private final VisitJourneyService service =
            new VisitJourneyService(visitRepository, movementRepository, environmentRepository);

    private final LocalDateTime start = LocalDateTime.of(2026, 10, 14, 9, 0);

    @Test
    void shouldListTheStepsInOrderWithTheTimeBetweenThem() {
        Visit visit = visitRepository.save(Visit.checkIn(UUID.randomUUID(), UUID.randomUUID(), "001", start));
        Environment room = environmentRepository.save(new Environment(UUID.randomUUID(), "Consultório 3",
                EnvironmentType.CONSULTATION_ROOM, true, Set.of()));
        movementRepository.save(VisitMovement.of(visit.getId(), MovementType.CHECKED_IN, start));
        movementRepository.save(VisitMovement.called(visit.getId(), start.plusMinutes(12), room.id()));
        movementRepository.save(VisitMovement.of(visit.getId(), MovementType.ATTENDANCE_STARTED, start.plusMinutes(14)));
        movementRepository.save(VisitMovement.forwarded(visit.getId(), start.plusMinutes(30),
                EnvironmentType.COLLECTION_ROOM));

        List<JourneyStep> journey = service.journey(visit.getId());

        assertThat(journey).extracting(JourneyStep::type).containsExactly(MovementType.CHECKED_IN,
                MovementType.CALLED, MovementType.ATTENDANCE_STARTED, MovementType.FORWARDED);
        assertThat(journey).extracting(JourneyStep::secondsSincePrevious).containsExactly(0L, 720L, 120L, 960L);
        assertThat(journey.get(1).environmentName()).isEqualTo("Consultório 3");
        assertThat(journey.get(3).destinationType()).isEqualTo(EnvironmentType.COLLECTION_ROOM);
    }

    @Test
    void shouldKeepTheStepWhenItsEnvironmentWasRemovedFromTheCatalog() {
        Visit visit = visitRepository.save(Visit.checkIn(UUID.randomUUID(), UUID.randomUUID(), "002", start));
        movementRepository.save(VisitMovement.called(visit.getId(), start, UUID.randomUUID()));

        assertThat(service.journey(visit.getId())).singleElement()
                .satisfies(step -> assertThat(step.environmentName()).isNull());
    }

    @Test
    void shouldFailForAnUnknownVisit() {
        assertThrows(VisitNotFoundException.class, () -> service.journey(UUID.randomUUID()));
    }
}
