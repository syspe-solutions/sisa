package br.com.sisa.triage.adapter.out.persistence;

import br.com.sisa.triage.domain.model.Triage;

final class TriagePersistenceMapper {

    private TriagePersistenceMapper() {
    }

    static TriageJpaEntity toEntity(Triage triage) {
        return new TriageJpaEntity(
                triage.getId(),
                triage.getPatientName(),
                triage.getVisitNumber(),
                triage.getAge(),
                triage.getSex(),
                triage.getArrivedAt(),
                triage.getChiefComplaint(),
                triage.getTriageColor(),
                triage.getFlowchart(),
                triage.getProfessionalName(),
                triage.getProfessionalLicenseNumber(),
                triage.getClassifiedAt());
    }

    static Triage toDomain(TriageJpaEntity entity) {
        return Triage.restore(
                entity.getId(),
                entity.getPatientName(),
                entity.getVisitNumber(),
                entity.getAge(),
                entity.getSex(),
                entity.getArrivedAt(),
                entity.getChiefComplaint(),
                entity.getTriageColor(),
                entity.getFlowchart(),
                entity.getProfessionalName(),
                entity.getProfessionalLicenseNumber(),
                entity.getClassifiedAt());
    }
}
