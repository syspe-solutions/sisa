package br.com.sisa.domain.environment;

import br.com.sisa.domain.exception.ConflictException;

public class EnvironmentDoesNotAttendServiceTypeException extends ConflictException {

    public EnvironmentDoesNotAttendServiceTypeException(String environmentName, String serviceTypeName) {
        super("O ambiente " + environmentName + " não atende " + serviceTypeName);
    }
}
