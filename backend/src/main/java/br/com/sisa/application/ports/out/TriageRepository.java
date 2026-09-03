package br.com.sisa.application.ports.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.sisa.domain.triage.Triage;

public interface TriageRepository {

    Triage save(Triage triage);

    Optional<Triage> findById(UUID id);

    Optional<Triage> findByVisitId(UUID visitId);

    List<Triage> findAll();
}
