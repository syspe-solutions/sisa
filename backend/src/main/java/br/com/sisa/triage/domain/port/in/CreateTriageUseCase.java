package br.com.sisa.triage.domain.port.in;

import br.com.sisa.triage.domain.model.Triage;

public interface CreateTriageUseCase {

    Triage create(CreateTriageCommand command);
}
