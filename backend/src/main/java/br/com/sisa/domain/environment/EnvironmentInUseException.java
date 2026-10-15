package br.com.sisa.domain.environment;

import br.com.sisa.domain.exception.ConflictException;

public class EnvironmentInUseException extends ConflictException {

    public EnvironmentInUseException(String name) {
        super("O ambiente " + name + " já recebeu chamadas e não pode ser removido; desative-o");
    }
}
