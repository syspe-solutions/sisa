package br.com.sisa.adapters.inbound.dto.v1;

import jakarta.validation.constraints.NotBlank;

public record MedicationRequest(
        @NotBlank String name,
        @NotBlank String dosage,
        String instructions) {
}
