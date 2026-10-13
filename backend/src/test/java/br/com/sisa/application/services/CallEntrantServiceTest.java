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
import br.com.sisa.application.ports.out.ServiceTypeRepository;
import br.com.sisa.application.ports.out.VisitRepository;
import br.com.sisa.application.usecases.reception.CalledPanelList;
import br.com.sisa.domain.reception.NoCurrentCallException;
import br.com.sisa.domain.reception.NoIssuedTicketException;
import br.com.sisa.domain.reception.NoPreviousCallException;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.ServiceTypeNotFoundException;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.reception.VisitStatus;

class CallEntrantServiceTest {

    private final ServiceType clinicoGeral = new ServiceType(UUID.randomUUID(), "CG", "Clínico Geral");

    private final List<Visit> visits = new ArrayList<>();
    private final List<CalledPanelList> publishedCalledPanelEntries = new ArrayList<>();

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

    private final CallEntrantService callEntrantService =
            new CallEntrantService(inMemoryVisitRepository, inMemoryServiceTypeRepository, spyingCalledPanelPublisher);

    private Visit issueTicket(String callCode, LocalDateTime arrivedAt) {
        Visit ticket = Visit.issueTicket(clinicoGeral.id(), callCode, arrivedAt);
        visits.add(ticket);
        return ticket;
    }

    @Test
    void shouldCallTheEarliestTicketByItsCodeAloneWithNoPatientName() {
        issueTicket("001", LocalDateTime.now().minusMinutes(1));
        issueTicket("002", LocalDateTime.now().minusMinutes(5));

        CalledPanelList called = callEntrantService.callNextEntrant("CG");

        assertThat(called.code()).isEqualTo("002");
        assertThat(called.patientName()).isNull();
        assertThat(publishedCalledPanelEntries).hasSize(1);
    }

    @Test
    void shouldThrowWhenNoTicketIsIssued() {
        assertThrows(NoIssuedTicketException.class, () -> callEntrantService.callNextEntrant("CG"));
    }

    @Test
    void shouldIgnoreAWaitingVisitAlreadyRegistered() {
        Visit registered = Visit.checkIn(UUID.randomUUID(), clinicoGeral.id(), "003", LocalDateTime.now());
        visits.add(registered);

        assertThrows(NoIssuedTicketException.class, () -> callEntrantService.callNextEntrant("CG"));
    }

    @Test
    void shouldThrowForUnknownServiceTypeCode() {
        assertThrows(ServiceTypeNotFoundException.class, () -> callEntrantService.callNextEntrant("UNKNOWN"));
    }

    @Test
    void shouldRecallTheCurrentEntrantWithoutAdvancingTheQueue() {
        issueTicket("004", LocalDateTime.now());
        callEntrantService.callNextEntrant("CG");

        CalledPanelList recalled = callEntrantService.callCurrentEntrant("CG");

        assertThat(recalled.code()).isEqualTo("004");
        assertThat(publishedCalledPanelEntries).hasSize(2);
    }

    @Test
    void shouldThrowWhenThereIsNoCurrentCall() {
        assertThrows(NoCurrentCallException.class, () -> callEntrantService.callCurrentEntrant("CG"));
    }

    @Test
    void shouldCallThePreviousEntrant() {
        issueTicket("005", LocalDateTime.now().minusMinutes(5));
        issueTicket("006", LocalDateTime.now());
        callEntrantService.callNextEntrant("CG");
        callEntrantService.callNextEntrant("CG");

        CalledPanelList previous = callEntrantService.callPreviousEntrant("CG");

        assertThat(previous.code()).isEqualTo("005");
    }

    @Test
    void shouldThrowWhenThereIsNoPreviousCall() {
        issueTicket("007", LocalDateTime.now());
        callEntrantService.callNextEntrant("CG");

        assertThrows(NoPreviousCallException.class, () -> callEntrantService.callPreviousEntrant("CG"));
    }
}
