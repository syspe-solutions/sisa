package br.com.sisa.application.usecases.document;

import java.util.UUID;

import br.com.sisa.domain.document.MedicalCertificate;

public interface FindMedicalCertificateUseCase {

    MedicalCertificate findById(UUID id);
}
