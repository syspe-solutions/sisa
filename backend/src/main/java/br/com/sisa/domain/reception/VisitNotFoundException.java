package br.com.sisa.domain.reception;

import java.util.UUID;

import br.com.sisa.domain.exception.ResourceNotFoundException;

public class VisitNotFoundException extends ResourceNotFoundException {

    public VisitNotFoundException(UUID id) {
        super("Visit not found: " + id);
    }
}
