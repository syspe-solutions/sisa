package br.com.sisa.domain.environment;

import java.util.Set;
import java.util.UUID;

/** A place in the clinic where patients are called to. An environment with no service types
 * attends any of them; otherwise only the listed ones. */
public record Environment(UUID id, String name, EnvironmentType type, boolean active, Set<UUID> serviceTypeIds) {

    public Environment {
        serviceTypeIds = Set.copyOf(serviceTypeIds);
    }

    public boolean attends(UUID serviceTypeId) {
        return serviceTypeIds.isEmpty() || serviceTypeIds.contains(serviceTypeId);
    }
}
