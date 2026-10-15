package br.com.sisa.application.usecases.environment;

import java.util.List;
import java.util.UUID;

import br.com.sisa.application.usecases.environment.commands.EnvironmentCommand;
import br.com.sisa.domain.environment.Environment;

public interface EnvironmentManagementUseCase {

    List<Environment> list();

    Environment findById(UUID id);

    Environment create(EnvironmentCommand command);

    Environment update(UUID id, EnvironmentCommand command);

    /** Fails with a conflict when calls already reference the environment; deactivate it instead. */
    void delete(UUID id);
}
