package br.com.sisa.domain.reception;

import br.com.sisa.domain.exception.ResourceNotFoundException;

public class ServiceTypeNotFoundException extends ResourceNotFoundException {

    public ServiceTypeNotFoundException(String code) {
        super("Service type not found: " + code);
    }
}
