package br.com.sisa.adapters.inbound.dto.v1;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateUserRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        String cpf,
        String licenseNumber,
        List<UUID> roleIds,
        @NotBlank String temporaryPassword) {
}
