package br.com.sisa.triage.adapter.in.web.v1.dto;

import java.time.LocalDateTime;

import br.com.sisa.triage.domain.model.TriageColor;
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
        @NotNull TriageColor triageColor,
        @NotBlank String flowchart,
        @NotBlank String professionalName,
        @NotBlank String professionalLicenseNumber) {
}
