package br.com.sisa.adapters.inbound.dto.v1;

import java.util.List;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String name,
        String email,
        String cpf,
        String licenseNumber,
        boolean active,
        boolean mustChangePassword,
        List<RoleResponse> roles) {
}
