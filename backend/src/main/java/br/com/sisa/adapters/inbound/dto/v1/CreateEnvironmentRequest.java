package br.com.sisa.adapters.inbound.dto.v1;

import java.util.Set;
import java.util.UUID;

import br.com.sisa.domain.environment.EnvironmentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** {@code serviceTypeIds} empty or absent means the environment attends any service type. */
public record CreateEnvironmentRequest(
        @NotBlank @Size(max = 255) String name,
        @NotNull EnvironmentType type,
        Set<UUID> serviceTypeIds) {
}
