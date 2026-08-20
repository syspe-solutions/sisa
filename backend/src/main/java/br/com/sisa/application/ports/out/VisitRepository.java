package br.com.sisa.application.ports.out;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.sisa.domain.reception.Visit;

public interface VisitRepository {

    Visit save(Visit visit);

    Optional<Visit> findById(UUID id);

    List<Visit> findAll();

    int countByServiceTypeAndDate(UUID serviceTypeId, LocalDate date);
}
