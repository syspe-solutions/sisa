package br.com.sisa.triage.domain.exception;

import java.util.UUID;

import br.com.sisa.shared.exception.ResourceNotFoundException;

public class TriageNotFoundException extends ResourceNotFoundException {

    public TriageNotFoundException(UUID id) {
        super("Triage not found: " + id);
    }
}
