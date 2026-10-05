package br.com.sisa.adapters.inbound.dto.v1;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record CreateReceptionRequest(
        @Pattern(regexp = "^\\d{3}$", message = "must be a 3-digit ticket code") String code,
        @NotBlank String cpf,
        @NotBlank String patientName,
        @Positive Integer age,
        @NotBlank String sex,
        @NotBlank String serviceTypeCode) {
}
