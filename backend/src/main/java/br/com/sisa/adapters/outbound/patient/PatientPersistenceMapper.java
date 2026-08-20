package br.com.sisa.adapters.outbound.patient;

import br.com.sisa.domain.patient.Patient;

final class PatientPersistenceMapper {

    private PatientPersistenceMapper() {
    }

    static PatientJpaEntity toEntity(Patient patient) {
        return new PatientJpaEntity(
                patient.getId(),
                patient.getCpf(),
                patient.getPatientName(),
                patient.getAge(),
                patient.getSex());
    }

    static Patient toDomain(PatientJpaEntity entity) {
        return Patient.restore(
                entity.getId(),
                entity.getCpf(),
                entity.getPatientName(),
                entity.getAge(),
                entity.getSex());
    }
}
