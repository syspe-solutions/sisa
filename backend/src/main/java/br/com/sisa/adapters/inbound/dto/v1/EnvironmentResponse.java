package br.com.sisa.adapters.inbound.dto.v1;

import java.util.Set;
import java.util.UUID;

import br.com.sisa.domain.environment.EnvironmentType;

public record EnvironmentResponse(UUID id, String name, EnvironmentType type, boolean active,
        Set<UUID> serviceTypeIds) {
}
