package br.com.sisa.adapters.inbound.dto;

import java.time.LocalDateTime;

import br.com.sisa.domain.triage.TriageColor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateTriageRequest(
        @NotBlank String patientName,
        @NotBlank String visitNumber,
        @Positive Integer age,
        @NotBlank String sex,
        @NotNull LocalDateTime arrivedAt,
        @NotBlank String chiefComplaint,
        @NotNull TriageColor riskColor,
        @NotBlank String flowchart,
        @NotBlank String practitionerName,
        @NotBlank String practitionerLicenseNumber) {
}
