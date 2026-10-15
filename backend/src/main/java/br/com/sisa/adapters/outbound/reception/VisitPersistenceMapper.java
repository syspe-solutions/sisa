package br.com.sisa.adapters.outbound.reception;

import br.com.sisa.domain.reception.Visit;

final class VisitPersistenceMapper {

    private VisitPersistenceMapper() {
    }

    static VisitJpaEntity toEntity(Visit visit) {
        return new VisitJpaEntity(
                visit.getId(),
                visit.getPatientId(),
                visit.getServiceTypeId(),
                visit.getCallCode(),
                visit.getArrivedAt(),
                visit.getStatus(),
                visit.getCalledAt(),
                visit.getCalledEnvironmentId(),
                visit.getDestinationType(),
                visit.getFinishedAt());
    }

    static Visit toDomain(VisitJpaEntity entity) {
        return Visit.restore(
                entity.getId(),
                entity.getPatientId(),
                entity.getServiceTypeId(),
                entity.getCallCode(),
                entity.getArrivedAt(),
                entity.getStatus(),
                entity.getCalledAt(),
                entity.getCalledEnvironmentId(),
                entity.getDestinationType(),
                entity.getFinishedAt());
    }
}
