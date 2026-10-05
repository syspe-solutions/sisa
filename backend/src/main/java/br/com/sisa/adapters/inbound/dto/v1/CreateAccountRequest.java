package br.com.sisa.adapters.inbound.dto.v1;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateAccountRequest (
    @NotNull @NotBlank String cpf,
    @NotNull @NotBlank String password,
    @NotNull @NotBlank String name
) {
}
