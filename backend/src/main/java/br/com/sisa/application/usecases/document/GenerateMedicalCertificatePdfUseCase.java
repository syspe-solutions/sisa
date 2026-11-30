package br.com.sisa.application.usecases.document;

import java.util.UUID;

public interface GenerateMedicalCertificatePdfUseCase {

    byte[] generatePdf(UUID id);
}
