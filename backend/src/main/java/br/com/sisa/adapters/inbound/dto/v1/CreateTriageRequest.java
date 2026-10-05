package br.com.sisa.adapters.inbound.dto.v1;

import java.util.UUID;

import br.com.sisa.domain.triage.TriageColor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateTriageRequest(
        @NotNull UUID visitId,
        @NotBlank String chiefComplaint,
        @NotNull TriageColor riskColor,
        @NotBlank String flowchart,
        @NotBlank String practitionerName,
        @NotBlank String practitionerLicenseNumber) {
}
