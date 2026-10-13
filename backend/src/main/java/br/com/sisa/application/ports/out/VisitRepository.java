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

    /** Registered patients waiting to be called in for consultation, oldest arrival first. */
    List<Visit> findWaitingByServiceType(UUID serviceTypeId);

    /** Totem tickets not registered yet, waiting to be called to the counter, oldest first. */
    List<Visit> findIssuedByServiceType(UUID serviceTypeId);

    /** Most recently called, already-registered patients, most recent first. */
    List<Visit> findMostRecentCalledPatient(UUID serviceTypeId, int limit);

    /** Most recently called, still-unregistered tickets, most recent first. */
    List<Visit> findMostRecentCalledEntrant(UUID serviceTypeId, int limit);
}
