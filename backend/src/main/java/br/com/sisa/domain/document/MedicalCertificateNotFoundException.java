package br.com.sisa.domain.document;

import java.util.UUID;

import br.com.sisa.domain.exception.ResourceNotFoundException;

public class MedicalCertificateNotFoundException extends ResourceNotFoundException {

    public MedicalCertificateNotFoundException(UUID id) {
        super("Medical certificate not found: " + id);
    }
}
