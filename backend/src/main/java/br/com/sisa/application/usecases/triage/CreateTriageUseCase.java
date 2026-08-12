package br.com.sisa.application.usecases.triage;

import br.com.sisa.application.usecases.triage.commands.CreateTriageCommand;
import br.com.sisa.domain.triage.Triage;

public interface CreateTriageUseCase {

    Triage create(CreateTriageCommand command);
}
