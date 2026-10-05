package br.com.sisa.domain.patient;

import br.com.sisa.domain.exception.ResourceNotFoundException;

public class PatientNotFoundException extends ResourceNotFoundException {

    public PatientNotFoundException(String reference) {
        super("Patient not found: " + reference);
    }
}
