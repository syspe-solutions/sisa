package br.com.sisa.domain.environment;

import br.com.sisa.domain.exception.ConflictException;

public class DuplicateEnvironmentException extends ConflictException {

    public DuplicateEnvironmentException(String name) {
        super("Já existe um ambiente chamado " + name);
    }
}
