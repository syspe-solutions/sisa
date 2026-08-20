package br.com.sisa.adapters.inbound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CreateReceptionRequest(
        @NotBlank String cpf,
        @NotBlank String patientName,
        @Positive Integer age,
        @NotBlank String sex,
        @NotBlank String serviceTypeCode) {
}
