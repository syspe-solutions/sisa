package br.com.sisa.adapters.inbound.dto.v1;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(@NotBlank String email, @NotBlank String password) {
}
