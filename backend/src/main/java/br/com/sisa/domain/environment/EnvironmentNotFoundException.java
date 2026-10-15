package br.com.sisa.domain.environment;

import java.util.UUID;

import br.com.sisa.domain.exception.ResourceNotFoundException;

public class EnvironmentNotFoundException extends ResourceNotFoundException {

    public EnvironmentNotFoundException(UUID id) {
        super("Environment not found: " + id);
    }
}
