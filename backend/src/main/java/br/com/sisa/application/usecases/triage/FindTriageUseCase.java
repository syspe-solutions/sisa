package br.com.sisa.application.usecases.triage;

import java.util.UUID;

import br.com.sisa.domain.triage.Triage;

public interface FindTriageUseCase {

    Triage findById(UUID id);

    /** The triage recorded for a visit; fails with not-found when the person was not triaged. */
    Triage findByVisitId(UUID visitId);
}
