package br.com.sisa.testsupport;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.sisa.application.ports.out.VisitRepository;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.reception.VisitStatus;

public class InMemoryVisitRepository implements VisitRepository {

    private final List<Visit> visits = new ArrayList<>();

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
        return visits.stream().map(Visit::getCallCode).toList();
    }

    @Override
    public List<Visit> findAll() {
        return List.copyOf(visits);
    }

    @Override
    public List<Visit> findByPatientId(UUID patientId) {
        return visits.stream().filter(visit -> patientId.equals(visit.getPatientId())).toList();
    }

    @Override
    public List<Visit> findMostRecent(int limit) {
        return visits.stream().sorted(Comparator.comparing(Visit::getArrivedAt).reversed()).limit(limit).toList();
    }

    @Override
    public List<Visit> findWaitingByServiceType(UUID serviceTypeId) {
        return byStatus(serviceTypeId, VisitStatus.WAITING);
    }

    @Override
    public List<Visit> findIssuedByServiceType(UUID serviceTypeId) {
        return byStatus(serviceTypeId, VisitStatus.ISSUED);
    }

    @Override
    public List<Visit> findMostRecentCalledPatient(UUID serviceTypeId, int limit) {
        return byStatus(serviceTypeId, VisitStatus.CALLED).stream()
                .filter(visit -> visit.getPatientId() != null)
                .sorted(Comparator.comparing(Visit::getCalledAt).reversed())
                .limit(limit)
                .toList();
    }

    @Override
    public List<Visit> findMostRecentCalledEntrant(UUID serviceTypeId, int limit) {
        return byStatus(serviceTypeId, VisitStatus.CALLED).stream()
                .filter(visit -> visit.getPatientId() == null)
                .sorted(Comparator.comparing(Visit::getCalledAt).reversed())
                .limit(limit)
                .toList();
    }

    private List<Visit> byStatus(UUID serviceTypeId, VisitStatus status) {
        return visits.stream()
                .filter(visit -> visit.getServiceTypeId().equals(serviceTypeId) && visit.getStatus() == status)
                .sorted(Comparator.comparing(Visit::getArrivedAt))
                .toList();
    }
}
