package br.com.sisa.domain.document;

import java.util.UUID;

import br.com.sisa.domain.exception.ResourceNotFoundException;

public class PrescriptionNotFoundException extends ResourceNotFoundException {

    public PrescriptionNotFoundException(UUID id) {
        super("Prescription not found: " + id);
    }
}
