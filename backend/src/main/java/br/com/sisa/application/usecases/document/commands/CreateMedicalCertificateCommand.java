package br.com.sisa.application.usecases.document.commands;

import java.time.LocalDate;
import java.util.UUID;

public record CreateMedicalCertificateCommand(
        UUID patientId,
        UUID visitId,
        UUID issuedByUserId,
        String issuedByName,
        String issuedByLicenseNumber,
        String reason,
        String cidCode,
        Integer restDays,
        LocalDate restStartDate) {
}
