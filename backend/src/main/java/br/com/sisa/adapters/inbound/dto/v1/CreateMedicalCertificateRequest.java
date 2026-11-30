package br.com.sisa.adapters.inbound.dto.v1;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateMedicalCertificateRequest(
        @NotNull UUID patientId,
        UUID visitId,
        @NotBlank String reason,
        String cidCode,
        @NotNull @Positive Integer restDays,
        @NotNull LocalDate restStartDate) {
}
