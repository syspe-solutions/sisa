package br.com.sisa.adapters.inbound.dto.v1;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PatientRequest(
        @NotBlank String cpf,
        @NotBlank String patientName,
        @NotNull @Min(0) @Max(130) Integer age,
        @NotBlank String sex) {
}
