package br.com.sisa.triage.domain.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.sisa.triage.domain.model.Triage;

public interface TriageRepository {

    Triage save(Triage triage);

    Optional<Triage> findById(UUID id);

    List<Triage> findAll();
}
