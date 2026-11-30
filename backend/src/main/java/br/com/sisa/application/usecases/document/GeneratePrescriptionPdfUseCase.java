package br.com.sisa.application.usecases.document;

import java.util.UUID;

public interface GeneratePrescriptionPdfUseCase {

    byte[] generatePdf(UUID id);
}
