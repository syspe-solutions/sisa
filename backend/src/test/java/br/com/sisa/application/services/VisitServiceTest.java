package br.com.sisa.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.sisa.application.ports.out.CalledPanelPublisher;
import br.com.sisa.testsupport.InMemoryEnvironmentRepository;
import br.com.sisa.application.ports.out.PatientRepository;
import br.com.sisa.application.ports.out.ServiceTypeRepository;
import br.com.sisa.application.ports.out.VisitRepository;
import br.com.sisa.application.usecases.reception.CalledPanelList;
import br.com.sisa.application.usecases.reception.VisitDetails;
import br.com.sisa.application.usecases.reception.commands.CheckInVisitCommand;
import br.com.sisa.domain.patient.Patient;
import br.com.sisa.domain.reception.DuplicateCallCodeException;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.ServiceTypeNotFoundException;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.reception.VisitNotFoundException;
import br.com.sisa.domain.reception.VisitStatus;
import br.com.sisa.testsupport.InMemoryVisitMovementRepository;
import br.com.sisa.domain.reception.MovementType;
import br.com.sisa.domain.reception.VisitMovement;

class VisitServiceTest {

    private final ServiceType clinicoGeral = new ServiceType(UUID.randomUUID(), "CG", "Clínico Geral");
    private final ServiceType ortopedia = new ServiceType(UUID.randomUUID(), "ORT", "Ortopedia");

    private final List<Patient> savedPatients = new ArrayList<>();
    private final List<Visit> savedVisits = new ArrayList<>();

    private final PatientRepository inMemoryPatientRepository = new PatientRepository() {
        @Override
        public Patient save(Patient patient) {
            savedPatients.add(patient);
            return patient;
        }

        @Override
        public Optional<Patient> findById(UUID id) {
            return savedPatients.stream().filter(patient -> patient.getId().equals(id)).findFirst();
        }

        @Override
        public br.com.sisa.application.common.PageResult<Patient> search(String query, int page, int size) {
            return new br.com.sisa.application.common.PageResult<>(List.copyOf(savedPatients), page, size,
                    savedPatients.size());
        }

        @Override
        public Optional<Patient> findByCpf(String cpf) {
            return savedPatients.stream().filter(patient -> patient.getCpf().equals(cpf)).findFirst();
        }
    };

    private final ServiceTypeRepository inMemoryServiceTypeRepository = new ServiceTypeRepository() {
        @Override
        public Optional<ServiceType> findById(UUID id) {
            return List.of(clinicoGeral, ortopedia).stream()
                    .filter(serviceType -> serviceType.id().equals(id))
                    .findFirst();
        }

        @Override
        public Optional<ServiceType> findByCode(String code) {
            return List.of(clinicoGeral, ortopedia).stream()
                    .filter(serviceType -> serviceType.code().equals(code))
                    .findFirst();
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
            return List.of(clinicoGeral, ortopedia);
        }
    };

    private final VisitRepository inMemoryVisitRepository = new VisitRepository() {
        @Override
        public Visit save(Visit visit) {
            boolean duplicate = savedVisits.stream().anyMatch(existing ->
                    !existing.getId().equals(visit.getId())
                            && existing.getCallCode().equals(visit.getCallCode())
                            && existing.getArrivedAt().toLocalDate().equals(visit.getArrivedAt().toLocalDate()));
            if (duplicate) {
                throw new org.springframework.dao.DataIntegrityViolationException("duplicate call code");
            }
            savedVisits.removeIf(existing -> existing.getId().equals(visit.getId()));
            savedVisits.add(visit);
            return visit;
        }

        @Override
        public Optional<Visit> findById(UUID id) {
            return savedVisits.stream().filter(visit -> visit.getId().equals(id)).findFirst();
        }

        @Override
        public Optional<Visit> findByCallCodeAndDate(String callCode, LocalDate date) {
            return savedVisits.stream()
                    .filter(visit -> visit.getCallCode().equals(callCode))
                    .filter(visit -> visit.getArrivedAt().toLocalDate().equals(date))
                    .findFirst();
        }

        @Override
        public List<String> findCallCodesByDate(LocalDate date) {
            return savedVisits.stream()
                    .filter(visit -> visit.getArrivedAt().toLocalDate().equals(date))
                    .map(Visit::getCallCode)
                    .toList();
        }

        @Override
        public List<Visit> findByPatientId(UUID patientId) {
            return savedVisits.stream().filter(visit -> patientId.equals(visit.getPatientId())).toList();
        }

        @Override
        public List<Visit> findAll() {
            return List.copyOf(savedVisits);
        }

        @Override
        public List<Visit> findMostRecent(int limit) {
            return savedVisits.stream()
                    .sorted(Comparator.comparing(Visit::getArrivedAt).reversed())
                    .limit(limit)
                    .toList();
        }

        @Override
        public List<Visit> findWaitingByServiceType(UUID serviceTypeId) {
            return savedVisits.stream()
                    .filter(visit -> visit.getServiceTypeId().equals(serviceTypeId))
                    .filter(visit -> visit.getStatus() == VisitStatus.WAITING)
                    .sorted(Comparator.comparing(Visit::getArrivedAt))
                    .toList();
        }

        @Override
        public List<Visit> findIssuedByServiceType(UUID serviceTypeId) {
            return savedVisits.stream()
                    .filter(visit -> visit.getServiceTypeId().equals(serviceTypeId))
                    .filter(visit -> visit.getStatus() == VisitStatus.ISSUED)
                    .sorted(Comparator.comparing(Visit::getArrivedAt))
                    .toList();
        }

        @Override
        public List<Visit> findMostRecentCalledPatient(UUID serviceTypeId, int limit) {
            return savedVisits.stream()
                    .filter(visit -> visit.getServiceTypeId().equals(serviceTypeId))
                    .filter(visit -> visit.getStatus() == VisitStatus.CALLED && visit.getPatientId() != null)
                    .sorted(Comparator.comparing(Visit::getCalledAt).reversed())
                    .limit(limit)
                    .toList();
        }

        @Override
        public List<Visit> findMostRecentCalledEntrant(UUID serviceTypeId, int limit) {
            return savedVisits.stream()
                    .filter(visit -> visit.getServiceTypeId().equals(serviceTypeId))
                    .filter(visit -> visit.getStatus() == VisitStatus.CALLED && visit.getPatientId() == null)
                    .sorted(Comparator.comparing(Visit::getCalledAt).reversed())
                    .limit(limit)
                    .toList();
        }
    };

    private final List<CalledPanelList> publishedCalledPanelEntries = new ArrayList<>();

    private final CalledPanelPublisher spyingCalledPanelPublisher = publishedCalledPanelEntries::add;

    private final InMemoryVisitMovementRepository movementRepository = new InMemoryVisitMovementRepository();

    private final VisitService visitService = new VisitService(
            inMemoryVisitRepository, inMemoryPatientRepository, inMemoryServiceTypeRepository,
            new InMemoryEnvironmentRepository(), movementRepository, spyingCalledPanelPublisher);

    @Test
    void shouldRegisterNewPatientAndUseGivenTicketCode() {
        CheckInVisitCommand command = new CheckInVisitCommand("001", "111.111.111-11", "Maria Silva", 34, "F", "CG");

        VisitDetails details = visitService.create(command);

        assertThat(details.visit().getId()).isNotNull();
        assertThat(details.visit().getCallCode()).isEqualTo("001");
        assertThat(details.patientName()).isEqualTo("Maria Silva");
        assertThat(savedPatients).hasSize(1);
        assertThat(savedPatients.get(0).getCpf()).isEqualTo("111.111.111-11");
    }

    @Test
    void shouldReuseExistingPatientByCpf() {
        visitService.create(new CheckInVisitCommand("001", "222.222.222-22", "João Souza", 40, "M", "CG"));
        VisitDetails second = visitService.create(
                new CheckInVisitCommand("002", "222.222.222-22", "João Souza", 40, "M", "ORT"));

        assertThat(savedPatients).hasSize(1);
        assertThat(second.visit().getPatientId()).isEqualTo(savedPatients.get(0).getId());
    }

    @Test
    void shouldRejectDuplicateTicketCodeOnSameDay() {
        visitService.create(new CheckInVisitCommand("003", "333.333.333-33", "Ana Costa", 28, "F", "CG"));

        CheckInVisitCommand duplicate =
                new CheckInVisitCommand("003", "444.444.444-44", "Bruno Lima", 50, "M", "ORT");

        assertThrows(DuplicateCallCodeException.class, () -> visitService.create(duplicate));
    }

    @Test
    void shouldFindVisitByTicketCode() {
        visitService.create(new CheckInVisitCommand("004", "555.555.555-55", "Carla Reis", 22, "F", "CG"));

        VisitDetails found = visitService.findByCallCode("004");

        assertThat(found.patientName()).isEqualTo("Carla Reis");
    }

    @Test
    void shouldThrowExceptionWhenServiceTypeDoesNotExist() {
        CheckInVisitCommand command =
                new CheckInVisitCommand("005", "666.666.666-66", "Duda Alves", 19, "F", "UNKNOWN");

        assertThrows(ServiceTypeNotFoundException.class, () -> visitService.create(command));
    }

    @Test
    void shouldThrowExceptionWhenVisitDoesNotExist() {
        assertThrows(VisitNotFoundException.class, () -> visitService.findById(UUID.randomUUID()));
    }

    @Test
    void shouldPublishToCalledPanelOnCheckIn() {
        visitService.create(new CheckInVisitCommand("007", "777.777.777-77", "Elis Souza", 27, "F", "ORT"));

        assertThat(publishedCalledPanelEntries).hasSize(1);
        assertThat(publishedCalledPanelEntries.get(0).code()).isEqualTo("007");
        assertThat(publishedCalledPanelEntries.get(0).room()).isEqualTo("Ortopedia");
        assertThat(publishedCalledPanelEntries.get(0).patientName()).isEqualTo("Elis Souza");
    }

    @Test
    void shouldReturnOnlyTheFiveMostRecentVisitsOnThePanelMostRecentFirst() {
        for (int ticket = 1; ticket <= 6; ticket++) {
            visitService.create(new CheckInVisitCommand(
                    "%03d".formatted(ticket), "700.000.000-%02d".formatted(ticket), "Paciente " + ticket, 30, "F",
                    "CG"));
        }

        List<CalledPanelList> panel = visitService.panel();

        assertThat(panel).hasSize(5);
        assertThat(panel).extracting(CalledPanelList::code)
                .containsExactly("006", "005", "004", "003", "002");
        assertThat(panel).extracting(CalledPanelList::room).containsOnly("Clínico Geral");
        assertThat(panel.get(0).patientName()).isEqualTo("Paciente 6");
    }

    @Test
    void shouldCompleteAnIssuedTicketKeepingItsCodeAndArrivalTime() {
        Visit ticket = inMemoryVisitRepository.save(
                Visit.issueTicket(clinicoGeral.id(), "010", java.time.LocalDateTime.now().minusMinutes(20)));

        VisitDetails details = visitService.create(
                new CheckInVisitCommand("010", "888.888.888-88", "Flávia Neri", 33, "F", "ORT"));

        assertThat(savedVisits).hasSize(1);
        assertThat(details.visit().getId()).isEqualTo(ticket.getId());
        assertThat(details.visit().getStatus()).isEqualTo(VisitStatus.WAITING);
        assertThat(details.visit().getArrivedAt()).isEqualTo(ticket.getArrivedAt());
        assertThat(details.visit().getServiceTypeId()).isEqualTo(ortopedia.id());
        assertThat(details.patientName()).isEqualTo("Flávia Neri");
    }

    @Test
    void shouldNotFindAnIssuedTicketByCodeUntilItIsRegistered() {
        inMemoryVisitRepository.save(
                Visit.issueTicket(clinicoGeral.id(), "011", java.time.LocalDateTime.now()));

        assertThrows(VisitNotFoundException.class, () -> visitService.findByCallCode("011"));
    }

    @Test
    void shouldListIssuedTicketsAndKeepThemOffThePanel() {
        inMemoryVisitRepository.save(
                Visit.issueTicket(clinicoGeral.id(), "012", java.time.LocalDateTime.now()));

        assertThat(visitService.list()).singleElement()
                .satisfies(details -> assertThat(details.patientName()).isNull());
        assertThat(visitService.panel()).isEmpty();
    }

    @Test
    void shouldShowATicketCalledToTheCounterOnThePanelWithNoNameYet() {
        Visit ticket = Visit.issueTicket(clinicoGeral.id(), "013", java.time.LocalDateTime.now());
        inMemoryVisitRepository.save(ticket.call(java.time.LocalDateTime.now(), null));

        assertThat(visitService.panel()).singleElement()
                .satisfies(entry -> {
                    assertThat(entry.code()).isEqualTo("013");
                    assertThat(entry.patientName()).isNull();
                });
    }

    @Test
    void shouldCompleteATicketThatWasAlreadyCalledToTheCounterBeforeRegistration() {
        Visit ticket = Visit.issueTicket(clinicoGeral.id(), "014", java.time.LocalDateTime.now().minusMinutes(5));
        inMemoryVisitRepository.save(ticket.call(java.time.LocalDateTime.now(), null));

        VisitDetails details = visitService.create(
                new CheckInVisitCommand("014", "999.999.999-99", "Gilda Nunes", 45, "F", "CG"));

        assertThat(savedVisits).hasSize(1);
        assertThat(details.visit().getId()).isEqualTo(ticket.getId());
        assertThat(details.visit().getStatus()).isEqualTo(VisitStatus.WAITING);
        assertThat(details.patientName()).isEqualTo("Gilda Nunes");
    }

    @Test
    void shouldRecordACheckInAndTheRegistrationOfATicketDifferently() {
        VisitDetails direct = visitService.create(
                new CheckInVisitCommand("001", "111.111.111-11", "Maria Silva", 34, "F", "CG"));
        Visit ticket = Visit.issueTicket(clinicoGeral.id(), "002", java.time.LocalDateTime.now());
        inMemoryVisitRepository.save(ticket);
        VisitDetails registered = visitService.create(
                new CheckInVisitCommand("002", "222.222.222-22", "João Souza", 40, "M", "CG"));

        assertThat(movementRepository.findByVisitId(direct.visit().getId()))
                .extracting(VisitMovement::type).containsExactly(MovementType.CHECKED_IN);
        assertThat(movementRepository.findByVisitId(registered.visit().getId()))
                .extracting(VisitMovement::type).containsExactly(MovementType.REGISTERED);
    }
}
