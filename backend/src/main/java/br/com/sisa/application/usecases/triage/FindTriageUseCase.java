package br.com.sisa.application.usecases.triage;

import java.util.UUID;

import br.com.sisa.domain.triage.Triage;

public interface FindTriageUseCase {

    Triage findById(UUID id);
}
