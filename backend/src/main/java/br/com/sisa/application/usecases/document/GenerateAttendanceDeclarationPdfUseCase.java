package br.com.sisa.application.usecases.document;

import java.util.UUID;

public interface GenerateAttendanceDeclarationPdfUseCase {

    byte[] generatePdf(UUID id);
}
