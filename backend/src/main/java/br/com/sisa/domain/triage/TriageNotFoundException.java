package br.com.sisa.domain.triage;

import java.util.UUID;

import br.com.sisa.domain.exception.ResourceNotFoundException;

public class TriageNotFoundException extends ResourceNotFoundException {

    public TriageNotFoundException(UUID id) {
        super("Triage not found: " + id);
    }

    private TriageNotFoundException(String message) {
        super(message);
    }

    public static TriageNotFoundException forVisit(UUID visitId) {
        return new TriageNotFoundException("Triage not found for visit: " + visitId);
    }
}
