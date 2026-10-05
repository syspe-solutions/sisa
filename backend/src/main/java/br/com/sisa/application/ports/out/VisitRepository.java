package br.com.sisa.application.ports.out;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.sisa.domain.reception.Visit;

public interface VisitRepository {

    Visit save(Visit visit);

    Optional<Visit> findById(UUID id);

    Optional<Visit> findByCallCodeAndDate(String callCode, LocalDate date);

    List<String> findCallCodesByDate(LocalDate date);

    List<Visit> findAll();

    List<Visit> findByPatientId(UUID patientId);

    List<Visit> findMostRecent(int limit);

    List<Visit> findWaitingByServiceType(UUID serviceTypeId);

    List<Visit> findMostRecentCalled(UUID serviceTypeId, int limit);
}
