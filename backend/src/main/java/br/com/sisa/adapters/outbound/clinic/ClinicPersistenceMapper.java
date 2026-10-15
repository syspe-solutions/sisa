package br.com.sisa.adapters.outbound.clinic;

import br.com.sisa.domain.clinic.Clinic;

final class ClinicPersistenceMapper {

    private ClinicPersistenceMapper() {
    }

    static ClinicJpaEntity toEntity(Clinic clinic) {
        return new ClinicJpaEntity(clinic.id(), clinic.name(), clinic.cnpj(), clinic.cnes());
    }

    static Clinic toDomain(ClinicJpaEntity entity) {
        return new Clinic(entity.getId(), entity.getName(), entity.getCnpj(), entity.getCnes());
    }
}
