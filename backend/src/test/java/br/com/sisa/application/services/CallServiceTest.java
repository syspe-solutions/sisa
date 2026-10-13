package br.com.sisa.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.sisa.application.ports.out.CalledPanelPublisher;
import br.com.sisa.application.ports.out.PatientRepository;
import br.com.sisa.application.ports.out.ServiceTypeRepository;
import br.com.sisa.application.ports.out.TriageRepository;
import br.com.sisa.application.ports.out.VisitRepository;
import br.com.sisa.application.usecases.reception.CalledPanelList;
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

    private final CalledPanelPublisher spyingCalledPanelPublisher = publishedCalledPanelEntries::add;

    private final CallService callService = new CallService(
            inMemoryVisitRepository, inMemoryPatientRepository, inMemoryServiceTypeRepository,
            inMemoryTriageRepository, spyingCalledPanelPublisher);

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

        CalledPanelList called = callService.callNext("CG");

        assertThat(called.code()).isEqualTo("002");
        assertThat(called.patientName()).isEqualTo("Paciente Vermelho");
        assertThat(publishedCalledPanelEntries).hasSize(1);
    }

    @Test
    void shouldFallBackToArrivalOrderWhenPriorityTies() {
        registerWaitingVisit("003", "Primeiro", LocalDateTime.now().minusMinutes(5));
        registerWaitingVisit("004", "Segundo", LocalDateTime.now().minusMinutes(1));

        CalledPanelList called = callService.callNext("CG");

        assertThat(called.code()).isEqualTo("003");
    }

    @Test
    void shouldThrowWhenNoVisitIsWaiting() {
        assertThrows(NoWaitingVisitException.class, () -> callService.callNext("CG"));
    }

    @Test
    void shouldIgnoreAnIssuedTicketThatHasNotBeenRegisteredYet() {
        visits.add(Visit.issueTicket(clinicoGeral.id(), "009", LocalDateTime.now().minusMinutes(10)));

        assertThrows(NoWaitingVisitException.class, () -> callService.callNext("CG"));
    }

    @Test
    void shouldThrowForUnknownServiceTypeCode() {
        assertThrows(ServiceTypeNotFoundException.class, () -> callService.callNext("UNKNOWN"));
    }

    @Test
    void shouldRecallTheCurrentVisitWithoutAdvancingTheQueue() {
        registerWaitingVisit("005", "Paciente Atual", LocalDateTime.now());
        callService.callNext("CG");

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
        callService.callNext("CG");
        callService.callNext("CG");

        CalledPanelList previous = callService.callPrevious("CG");

        assertThat(previous.code()).isEqualTo("006");
    }

    @Test
    void shouldThrowWhenThereIsNoPreviousCall() {
        registerWaitingVisit("008", "Único", LocalDateTime.now());
        callService.callNext("CG");

        assertThrows(NoPreviousCallException.class, () -> callService.callPrevious("CG"));
    }
}
