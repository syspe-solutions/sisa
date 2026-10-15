package br.com.sisa.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import br.com.sisa.application.ports.out.ServiceTypeRepository;
import br.com.sisa.application.ports.out.VisitRepository;
import br.com.sisa.application.usecases.reception.TicketDetails;
import br.com.sisa.application.usecases.reception.commands.IssueTicketCommand;
import br.com.sisa.domain.reception.DuplicateCallCodeException;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.ServiceTypeNotFoundException;
import br.com.sisa.domain.reception.TicketLimitReachedException;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.reception.VisitStatus;
import br.com.sisa.testsupport.InMemoryVisitMovementRepository;
import br.com.sisa.domain.reception.MovementType;
import br.com.sisa.domain.reception.VisitMovement;

class TicketServiceTest {

    private final ServiceType clinicoGeral = new ServiceType(UUID.randomUUID(), "CG", "Clínico Geral");

    private final List<Visit> visits = new ArrayList<>();
    private int collisionsToSimulate = 0;

    private final VisitRepository visitRepository = new VisitRepository() {
        @Override
        public Visit save(Visit visit) {
            if (collisionsToSimulate > 0) {
                collisionsToSimulate--;
                throw new DataIntegrityViolationException("duplicate call code");
            }
            visits.add(visit);
            return visit;
        }

        @Override
        public List<String> findCallCodesByDate(LocalDate date) {
            return visits.stream().map(Visit::getCallCode).toList();
        }

        @Override
        public Optional<Visit> findById(UUID id) {
            return Optional.empty();
        }

        @Override
        public Optional<Visit> findByCallCodeAndDate(String callCode, LocalDate date) {
            return Optional.empty();
        }

        @Override
        public List<Visit> findByPatientId(UUID patientId) {
            return visits.stream().filter(visit -> patientId.equals(visit.getPatientId())).toList();
        }

        @Override
        public List<Visit> findAll() {
            return List.copyOf(visits);
        }

        @Override
        public List<Visit> findMostRecent(int limit) {
            return List.of();
        }

        @Override
        public List<Visit> findWaitingByServiceType(UUID serviceTypeId) {
            return List.of();
        }

        @Override
        public List<Visit> findIssuedByServiceType(UUID serviceTypeId) {
            return List.of();
        }

        @Override
        public List<Visit> findMostRecentCalledPatient(UUID serviceTypeId, int limit) {
            return List.of();
        }

        @Override
        public List<Visit> findMostRecentCalledEntrant(UUID serviceTypeId, int limit) {
            return List.of();
        }
    };

    private final ServiceTypeRepository serviceTypeRepository = new ServiceTypeRepository() {
        @Override
        public Optional<ServiceType> findById(UUID id) {
            return Optional.of(clinicoGeral).filter(type -> type.id().equals(id));
        }

        @Override
        public Optional<ServiceType> findByCode(String code) {
            return Optional.of(clinicoGeral).filter(type -> type.code().equals(code));
        }

        @Override
        public ServiceType save(ServiceType serviceType) {
            return serviceType;
        }

        @Override
        public void deleteById(UUID id) {
        }

        @Override
        public List<ServiceType> findAll() {
            return List.of(clinicoGeral);
        }
    };

    private final InMemoryVisitMovementRepository movementRepository = new InMemoryVisitMovementRepository();

    private final TicketService ticketService =
            new TicketService(visitRepository, serviceTypeRepository, movementRepository);

    @Test
    void shouldIssueTicketsWithSequentialThreeDigitCodes() {
        TicketDetails first = ticketService.issue(new IssueTicketCommand("CG"));
        TicketDetails second = ticketService.issue(new IssueTicketCommand("CG"));

        assertThat(first.visit().getCallCode()).isEqualTo("001");
        assertThat(second.visit().getCallCode()).isEqualTo("002");
        assertThat(first.serviceType().name()).isEqualTo("Clínico Geral");
    }

    @Test
    void shouldIssueAnUnregisteredTicketOutOfTheCallQueue() {
        Visit ticket = ticketService.issue(new IssueTicketCommand("CG")).visit();

        assertThat(ticket.getStatus()).isEqualTo(VisitStatus.ISSUED);
        assertThat(ticket.getPatientId()).isNull();
        assertThat(ticket.getArrivedAt()).isNotNull();
    }

    @Test
    void shouldContinueAfterTheHighestCodeAlreadyUsedToday() {
        visits.add(Visit.checkIn(UUID.randomUUID(), clinicoGeral.id(), "204", LocalDateTime.now()));

        assertThat(ticketService.issue(new IssueTicketCommand("CG")).visit().getCallCode()).isEqualTo("205");
    }

    @Test
    void shouldRetryWithTheNextCodeWhenAnotherTicketTookTheSameNumber() {
        collisionsToSimulate = 1;

        assertThat(ticketService.issue(new IssueTicketCommand("CG")).visit().getCallCode()).isEqualTo("001");
    }

    @Test
    void shouldGiveUpAfterRepeatedCollisions() {
        collisionsToSimulate = 3;

        assertThrows(DuplicateCallCodeException.class, () -> ticketService.issue(new IssueTicketCommand("CG")));
    }

    @Test
    void shouldRejectWhenTheDailyLimitIsReached() {
        visits.add(Visit.checkIn(UUID.randomUUID(), clinicoGeral.id(), "999", LocalDateTime.now()));

        assertThrows(TicketLimitReachedException.class, () -> ticketService.issue(new IssueTicketCommand("CG")));
    }

    @Test
    void shouldRejectUnknownServiceType() {
        assertThrows(ServiceTypeNotFoundException.class,
                () -> ticketService.issue(new IssueTicketCommand("XYZ")));
    }

    @Test
    void shouldRecordTheTicketAsTheFirstStepOfTheJourney() {
        Visit ticket = ticketService.issue(new IssueTicketCommand("CG")).visit();

        assertThat(movementRepository.findByVisitId(ticket.getId()))
                .extracting(VisitMovement::type).containsExactly(MovementType.TICKET_ISSUED);
    }
}
