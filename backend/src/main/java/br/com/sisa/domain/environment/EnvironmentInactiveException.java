package br.com.sisa.domain.environment;

import br.com.sisa.domain.exception.ConflictException;

public class EnvironmentInactiveException extends ConflictException {

    public EnvironmentInactiveException(String name) {
        super("O ambiente " + name + " está desativado");
    }
}
