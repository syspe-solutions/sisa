package br.com.sisa.adapters.inbound.dto.v1;

import jakarta.validation.constraints.NotBlank;

public record UpdateServiceTypeRequest(@NotBlank String name) {
}
