package br.com.sisa.adapters.outbound.document;

import br.com.sisa.domain.document.Prescription;

final class PrescriptionPersistenceMapper {

    private PrescriptionPersistenceMapper() {
    }

    static PrescriptionJpaEntity toEntity(Prescription prescription) {
        return new PrescriptionJpaEntity(
            prescription.getId(),
            prescription.getPatientId(),
            prescription.getVisitId(),
            prescription.getIssuedByUserId(),
            prescription.getIssuedByName(),
            prescription.getIssuedByLicenseNumber(),
            prescription.getMedications(),
            prescription.getInstructions(),
            prescription.getIssuedAt());
    }

    static Prescription toDomain(PrescriptionJpaEntity entity) {
        return Prescription.restore(
            entity.getId(),
            entity.getPatientId(),
            entity.getVisitId(),
            entity.getIssuedByUserId(),
            entity.getIssuedByName(),
            entity.getIssuedByLicenseNumber(),
            entity.getMedications(),
            entity.getInstructions(),
            entity.getIssuedAt());
    }
}
