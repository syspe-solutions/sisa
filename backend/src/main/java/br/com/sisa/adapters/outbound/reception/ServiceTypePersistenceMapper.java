package br.com.sisa.adapters.outbound.reception;

import br.com.sisa.domain.reception.ServiceType;

final class ServiceTypePersistenceMapper {

    private ServiceTypePersistenceMapper() {
    }

    static ServiceType toDomain(ServiceTypeJpaEntity entity) {
        return new ServiceType(entity.getId(), entity.getCode(), entity.getName());
    }
}
