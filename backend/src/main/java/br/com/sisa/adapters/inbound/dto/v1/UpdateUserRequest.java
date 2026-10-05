package br.com.sisa.adapters.inbound.dto.v1;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;

public record UpdateUserRequest(
        @NotBlank String name,
        String cpf,
        String licenseNumber,
        List<UUID> roleIds) {
}
