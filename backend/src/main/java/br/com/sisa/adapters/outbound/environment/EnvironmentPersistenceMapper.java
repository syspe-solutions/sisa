package br.com.sisa.adapters.outbound.environment;

import java.util.HashSet;

import br.com.sisa.domain.environment.Environment;

final class EnvironmentPersistenceMapper {

    private EnvironmentPersistenceMapper() {
    }

    static EnvironmentJpaEntity toEntity(Environment environment) {
        return new EnvironmentJpaEntity(environment.id(), environment.name(), environment.type(),
                environment.active(), new HashSet<>(environment.serviceTypeIds()));
    }

    static Environment toDomain(EnvironmentJpaEntity entity) {
        return new Environment(entity.getId(), entity.getName(), entity.getType(), entity.isActive(),
                entity.getServiceTypeIds());
    }
}
