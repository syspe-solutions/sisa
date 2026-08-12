package br.com.sisa.domain.triage;

import java.util.UUID;

import br.com.sisa.domain.exception.ResourceNotFoundException;

public class TriageNotFoundException extends ResourceNotFoundException {

    public TriageNotFoundException(UUID id) {
        super("Triage not found: " + id);
    }
}
