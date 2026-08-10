package br.com.sisa.triage.domain.port.in;

import java.util.UUID;

import br.com.sisa.triage.domain.model.Triage;

public interface FindTriageUseCase {

    Triage findById(UUID id);
}
