package br.com.sisa.adapters.outbound.triage;

import br.com.sisa.domain.triage.Triage;

final class TriagePersistenceMapper {

    private TriagePersistenceMapper() {
    }

    static TriageJpaEntity toEntity(Triage triage) {
        return new TriageJpaEntity(
            triage.getId(),
            triage.getVisitId(),
            triage.getChiefComplaint(),
            triage.getRiskColor(),
            triage.getFlowchart(),
            triage.getPractitionerName(),
            triage.getPractitionerLicenseNumber(),
            triage.getClassifiedAt());
    }

    static Triage toDomain(TriageJpaEntity entity) {
        return Triage.restore(
            entity.getId(),
            entity.getVisitId(),
            entity.getChiefComplaint(),
            entity.getRiskColor(),
            entity.getFlowchart(),
            entity.getPractitionerName(),
            entity.getPractitionerLicenseNumber(),
            entity.getClassifiedAt());
    }
}
