package br.com.sisa.adapters.inbound.dto.v1;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateServiceTypeRequest(
        @NotBlank @Pattern(regexp = "^[A-Za-z]{2,20}$", message = "must be 2 to 20 letters") String code,
        @NotBlank String name) {
}
