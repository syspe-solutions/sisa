package br.com.sisa.adapters.inbound.dto.v1;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record MedicalCertificateResponse(
        UUID id,
        UUID patientId,
        UUID visitId,
        String issuedByName,
        String issuedByLicenseNumber,
        String reason,
        String cidCode,
        Integer restDays,
        LocalDate restStartDate,
        LocalDateTime issuedAt) {
}
