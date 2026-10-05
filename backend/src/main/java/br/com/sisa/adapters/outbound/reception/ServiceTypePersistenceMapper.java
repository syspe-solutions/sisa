package br.com.sisa.adapters.outbound.reception;

import br.com.sisa.domain.reception.ServiceType;

final class ServiceTypePersistenceMapper {

    private ServiceTypePersistenceMapper() {
    }

    static ServiceTypeJpaEntity toEntity(ServiceType serviceType) {
        return new ServiceTypeJpaEntity(serviceType.id(), serviceType.code(), serviceType.name());
    }

    static ServiceType toDomain(ServiceTypeJpaEntity entity) {
        return new ServiceType(entity.getId(), entity.getCode(), entity.getName());
    }
}
