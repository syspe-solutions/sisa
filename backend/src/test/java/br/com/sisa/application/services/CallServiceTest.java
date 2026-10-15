package br.com.sisa.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.sisa.application.ports.out.CalledPanelPublisher;
import br.com.sisa.application.ports.out.PatientRepository;
import br.com.sisa.application.ports.out.ServiceTypeRepository;
import br.com.sisa.application.ports.out.TriageRepository;
import br.com.sisa.application.ports.out.VisitRepository;
import br.com.sisa.application.usecases.reception.CalledPanelList;
import br.com.sisa.domain.environment.Environment;
import br.com.sisa.domain.environment.EnvironmentDoesNotAttendServiceTypeException;
import br.com.sisa.domain.environment.EnvironmentInactiveException;
import br.com.sisa.domain.environment.EnvironmentNotFoundException;
import br.com.sisa.domain.environment.EnvironmentType;
import br.com.sisa.domain.patient.Patient;
import br.com.sisa.domain.reception.NoCurrentCallException;
import br.com.sisa.domain.reception.NoPreviousCallException;
import br.com.sisa.domain.reception.NoWaitingVisitException;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.ServiceTypeNotFoundException;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.reception.VisitStatus;
import br.com.sisa.domain.triage.Triage;
import br.com.sisa.domain.triage.TriageColor;
import br.com.sisa.testsupport.InMemoryEnvironmentRepository;
import br.com.sisa.testsupport.InMemoryVisitMovementRepository;
import br.com.sisa.domain.reception.MovementType;

class CallServiceTest {

    private final ServiceType clinicoGeral = new ServiceType(UUID.randomUUID(), "CG", "Clínico Geral");

    private final List<Patient> patients = new ArrayList<>();
    private final List<Visit> visits = new ArrayList<>();
    private final List<Triage> triages = new ArrayList<>();
    private final List<CalledPanelList> publishedCalledPanelEntries = new ArrayList<>();

    private final PatientRepository inMemoryPatientRepository = new PatientRepository() {
        @Override
        public Patient save(Patient patient) {
            patients.add(patient);
            return patient;
        }

        @Override
        public Optional<Patient> findById(UUID id) {
            return patients.stream().filter(patient -> patient.getId().equals(id)).findFirst();
        }

        @Override
        public br.com.sisa.application.common.PageResult<Patient> search(String query, int page, int size) {
            return new br.com.sisa.application.common.PageResult<>(List.copyOf(patients), page, size,
                    patients.size());
        }

        @Override
        public Optional<Patient> findByCpf(String cpf) {
            return patients.stream().filter(patient -> patient.getCpf().equals(cpf)).findFirst();
        }
    };

    private final ServiceTypeRepository inMemoryServiceTypeRepository = new ServiceTypeRepository() {
        @Override
        public Optional<ServiceType> findById(UUID id) {
            return Optional.of(clinicoGeral).filter(serviceType -> serviceType.id().equals(id));
        }

        @Override
        public Optional<ServiceType> findByCode(String code) {
            return Optional.of(clinicoGeral).filter(serviceType -> serviceType.code().equals(code));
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

    private final TriageRepository inMemoryTriageRepository = new TriageRepository() {
        @Override
        public Triage save(Triage triage) {
            triages.add(triage);
            return triage;
        }

        @Override
        public Optional<Triage> findById(UUID id) {
            return triages.stream().filter(triage -> triage.getId().equals(id)).findFirst();
        }

        @Override
        public Optional<Triage> findByVisitId(UUID visitId) {
            return triages.stream().filter(triage -> triage.getVisitId().equals(visitId)).findFirst();
        }

        @Override
        public List<Triage> findAll() {
            return List.copyOf(triages);
        }
    };

    private final VisitRepository inMemoryVisitRepository = new VisitRepository() {
        @Override
        public Visit save(Visit visit) {
            visits.removeIf(existing -> existing.getId().equals(visit.getId()));
            visits.add(visit);
            return visit;
        }

        @Override
        public Optional<Visit> findById(UUID id) {
            return visits.stream().filter(visit -> visit.getId().equals(id)).findFirst();
        }

        @Override
        public Optional<Visit> findByCallCodeAndDate(String callCode, LocalDate date) {
            return visits.stream().filter(visit -> visit.getCallCode().equals(callCode)).findFirst();
        }

        @Override
        public List<String> findCallCodesByDate(LocalDate date) {
            return visits.stream()
                    .filter(visit -> visit.getArrivedAt().toLocalDate().equals(date))
                    .map(Visit::getCallCode)
                    .toList();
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
            return visits.stream().sorted(Comparator.comparing(Visit::getArrivedAt).reversed())
                    .limit(limit)
                    .toList();
        }

        @Override
        public List<Visit> findWaitingByServiceType(UUID serviceTypeId) {
            return visits.stream()
                    .filter(visit -> visit.getServiceTypeId().equals(serviceTypeId))
                    .filter(visit -> visit.getStatus() == VisitStatus.WAITING)
                    .sorted(Comparator.comparing(Visit::getArrivedAt))
                    .toList();
        }

        @Override
        public List<Visit> findIssuedByServiceType(UUID serviceTypeId) {
            return visits.stream()
                    .filter(visit -> visit.getServiceTypeId().equals(serviceTypeId))
                    .filter(visit -> visit.getStatus() == VisitStatus.ISSUED)
                    .sorted(Comparator.comparing(Visit::getArrivedAt))
                    .toList();
        }

        @Override
        public List<Visit> findMostRecentCalledPatient(UUID serviceTypeId, int limit) {
            return visits.stream()
                    .filter(visit -> visit.getServiceTypeId().equals(serviceTypeId))
                    .filter(visit -> visit.getStatus() == VisitStatus.CALLED && visit.getPatientId() != null)
                    .sorted(Comparator.comparing(Visit::getCalledAt).reversed())
                    .limit(limit)
                    .toList();
        }

        @Override
        public List<Visit> findMostRecentCalledEntrant(UUID serviceTypeId, int limit) {
            return visits.stream()
                    .filter(visit -> visit.getServiceTypeId().equals(serviceTypeId))
                    .filter(visit -> visit.getStatus() == VisitStatus.CALLED && visit.getPatientId() == null)
                    .sorted(Comparator.comparing(Visit::getCalledAt).reversed())
                    .limit(limit)
                    .toList();
        }
    };

    private final InMemoryEnvironmentRepository inMemoryEnvironmentRepository = new InMemoryEnvironmentRepository();

    private final CalledPanelPublisher spyingCalledPanelPublisher = publishedCalledPanelEntries::add;

    private final InMemoryVisitMovementRepository movementRepository = new InMemoryVisitMovementRepository();

    private final CallService callService = new CallService(
            inMemoryVisitRepository, inMemoryPatientRepository, inMemoryServiceTypeRepository,
            inMemoryTriageRepository, inMemoryEnvironmentRepository, movementRepository, spyingCalledPanelPublisher);

    private Visit registerWaitingVisit(String callCode, String patientName, LocalDateTime arrivedAt) {
        Patient patient = Patient.register(callCode + "-cpf", patientName, 30, "F");
        patients.add(patient);
        Visit visit = Visit.checkIn(patient.getId(), clinicoGeral.id(), callCode, arrivedAt);
        visits.add(visit);
        return visit;
    }

    private void classify(Visit visit, TriageColor riskColor) {
        triages.add(Triage.classify(visit.getId(), "Queixa", riskColor, "Fluxo", "Enf. Ana", "123456"));
    }

    @Test
    void shouldCallTheMostUrgentWaitingVisitFirst() {
        Visit earlierButGreen = registerWaitingVisit("001", "Paciente Verde", LocalDateTime.now().minusMinutes(10));
        Visit laterButRed = registerWaitingVisit("002", "Paciente Vermelho", LocalDateTime.now().minusMinutes(1));
        classify(earlierButGreen, TriageColor.GREEN);
        classify(laterButRed, TriageColor.RED);

        CalledPanelList called = callService.callNext("CG", null);

        assertThat(called.code()).isEqualTo("002");
        assertThat(called.patientName()).isEqualTo("Paciente Vermelho");
        assertThat(publishedCalledPanelEntries).hasSize(1);
    }

    @Test
    void shouldFallBackToArrivalOrderWhenPriorityTies() {
        registerWaitingVisit("003", "Primeiro", LocalDateTime.now().minusMinutes(5));
        registerWaitingVisit("004", "Segundo", LocalDateTime.now().minusMinutes(1));

        CalledPanelList called = callService.callNext("CG", null);

        assertThat(called.code()).isEqualTo("003");
    }

    @Test
    void shouldThrowWhenNoVisitIsWaiting() {
        assertThrows(NoWaitingVisitException.class, () -> callService.callNext("CG", null));
    }

    @Test
    void shouldIgnoreAnIssuedTicketThatHasNotBeenRegisteredYet() {
        visits.add(Visit.issueTicket(clinicoGeral.id(), "009", LocalDateTime.now().minusMinutes(10)));

        assertThrows(NoWaitingVisitException.class, () -> callService.callNext("CG", null));
    }

    @Test
    void shouldThrowForUnknownServiceTypeCode() {
        assertThrows(ServiceTypeNotFoundException.class, () -> callService.callNext("UNKNOWN", null));
    }

    @Test
    void shouldRecallTheCurrentVisitWithoutAdvancingTheQueue() {
        registerWaitingVisit("005", "Paciente Atual", LocalDateTime.now());
        callService.callNext("CG", null);

        CalledPanelList recalled = callService.callCurrent("CG");

        assertThat(recalled.code()).isEqualTo("005");
        assertThat(publishedCalledPanelEntries).hasSize(2);
    }

    @Test
    void shouldThrowWhenThereIsNoCurrentCall() {
        assertThrows(NoCurrentCallException.class, () -> callService.callCurrent("CG"));
    }

    @Test
    void shouldCallThePreviousVisit() {
        registerWaitingVisit("006", "Antes", LocalDateTime.now().minusMinutes(5));
        registerWaitingVisit("007", "Atual", LocalDateTime.now());
        callService.callNext("CG", null);
        callService.callNext("CG", null);

        CalledPanelList previous = callService.callPrevious("CG");

        assertThat(previous.code()).isEqualTo("006");
    }

    @Test
    void shouldThrowWhenThereIsNoPreviousCall() {
        registerWaitingVisit("008", "Único", LocalDateTime.now());
        callService.callNext("CG", null);

        assertThrows(NoPreviousCallException.class, () -> callService.callPrevious("CG"));
    }

    private Environment saveEnvironment(boolean active, Set<UUID> serviceTypeIds) {
        return inMemoryEnvironmentRepository.save(
                new Environment(UUID.randomUUID(), "Consultório 3", EnvironmentType.CONSULTATION_ROOM, active,
                        serviceTypeIds));
    }

    @Test
    void shouldShowTheEnvironmentTheVisitWasCalledTo() {
        Environment room = saveEnvironment(true, Set.of());
        Visit visit = registerWaitingVisit("010", "Paciente", LocalDateTime.now());

        CalledPanelList called = callService.callNext("CG", room.id());

        assertThat(called.room()).isEqualTo("Consultório 3");
        assertThat(inMemoryVisitRepository.findById(visit.getId()).orElseThrow().getCalledEnvironmentId())
                .isEqualTo(room.id());
    }

    @Test
    void shouldKeepShowingTheOriginalEnvironmentWhenRecalling() {
        Environment room = saveEnvironment(true, Set.of(clinicoGeral.id()));
        registerWaitingVisit("011", "Paciente", LocalDateTime.now());
        callService.callNext("CG", room.id());

        CalledPanelList recalled = callService.callCurrent("CG");

        assertThat(recalled.room()).isEqualTo("Consultório 3");
    }

    @Test
    void shouldFallBackToTheServiceTypeNameWithoutAnEnvironment() {
        registerWaitingVisit("012", "Paciente", LocalDateTime.now());

        assertThat(callService.callNext("CG", null).room()).isEqualTo("Clínico Geral");
    }

    @Test
    void shouldRefuseAnInactiveEnvironmentWithoutConsumingTheQueue() {
        Environment room = saveEnvironment(false, Set.of());
        Visit visit = registerWaitingVisit("013", "Paciente", LocalDateTime.now());

        assertThrows(EnvironmentInactiveException.class, () -> callService.callNext("CG", room.id()));
        assertThat(inMemoryVisitRepository.findById(visit.getId()).orElseThrow().getStatus())
                .isEqualTo(VisitStatus.WAITING);
    }

    @Test
    void shouldRefuseAnEnvironmentThatDoesNotAttendTheServiceType() {
        Environment room = saveEnvironment(true, Set.of(UUID.randomUUID()));
        registerWaitingVisit("014", "Paciente", LocalDateTime.now());

        assertThrows(EnvironmentDoesNotAttendServiceTypeException.class,
                () -> callService.callNext("CG", room.id()));
    }

    @Test
    void shouldRefuseAnUnknownEnvironment() {
        registerWaitingVisit("015", "Paciente", LocalDateTime.now());

        assertThrows(EnvironmentNotFoundException.class, () -> callService.callNext("CG", UUID.randomUUID()));
    }

    @Test
    void shouldOnlyCallFromTheQueueOfTheEnvironmentsKind() {
        Environment collectionRoom = inMemoryEnvironmentRepository.save(new Environment(UUID.randomUUID(),
                "Coleta 1", EnvironmentType.COLLECTION_ROOM, true, Set.of()));
        Environment doctorRoom = saveEnvironment(true, Set.of());
        Visit visit = registerWaitingVisit("016", "Paciente", LocalDateTime.now());
        inMemoryVisitRepository.save(visit.forwardTo(EnvironmentType.CONSULTATION_ROOM));

        assertThrows(NoWaitingVisitException.class, () -> callService.callNext("CG", collectionRoom.id()));
        assertThat(callService.callNext("CG", doctorRoom.id()).code()).isEqualTo("016");
    }

    @Test
    void shouldRecordWhereTheVisitWasCalled() {
        Environment room = saveEnvironment(true, Set.of());
        Visit visit = registerWaitingVisit("017", "Paciente", LocalDateTime.now());

        callService.callNext("CG", room.id());

        assertThat(movementRepository.findByVisitId(visit.getId())).singleElement().satisfies(movement -> {
            assertThat(movement.type()).isEqualTo(MovementType.CALLED);
            assertThat(movement.environmentId()).isEqualTo(room.id());
        });
    }

    @Test
    void shouldNotRecordARecallAsANewStep() {
        Visit visit = registerWaitingVisit("018", "Paciente", LocalDateTime.now());
        callService.callNext("CG", null);

        callService.callCurrent("CG");

        assertThat(movementRepository.findByVisitId(visit.getId())).hasSize(1);
    }
}
