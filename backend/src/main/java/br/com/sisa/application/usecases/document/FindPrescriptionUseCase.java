package br.com.sisa.application.usecases.document;

import java.util.UUID;

import br.com.sisa.domain.document.Prescription;

public interface FindPrescriptionUseCase {

    Prescription findById(UUID id);
}
