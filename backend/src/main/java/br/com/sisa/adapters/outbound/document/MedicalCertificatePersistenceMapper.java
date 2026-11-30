package br.com.sisa.adapters.outbound.document;

import br.com.sisa.domain.document.MedicalCertificate;

final class MedicalCertificatePersistenceMapper {

    private MedicalCertificatePersistenceMapper() {
    }

    static MedicalCertificateJpaEntity toEntity(MedicalCertificate medicalCertificate) {
        return new MedicalCertificateJpaEntity(
            medicalCertificate.getId(),
            medicalCertificate.getPatientId(),
            medicalCertificate.getVisitId(),
            medicalCertificate.getIssuedByUserId(),
            medicalCertificate.getIssuedByName(),
            medicalCertificate.getIssuedByLicenseNumber(),
            medicalCertificate.getReason(),
            medicalCertificate.getCidCode(),
            medicalCertificate.getRestDays(),
            medicalCertificate.getRestStartDate(),
            medicalCertificate.getIssuedAt());
    }

    static MedicalCertificate toDomain(MedicalCertificateJpaEntity entity) {
        return MedicalCertificate.restore(
            entity.getId(),
            entity.getPatientId(),
            entity.getVisitId(),
            entity.getIssuedByUserId(),
            entity.getIssuedByName(),
            entity.getIssuedByLicenseNumber(),
            entity.getReason(),
            entity.getCidCode(),
            entity.getRestDays(),
            entity.getRestStartDate(),
            entity.getIssuedAt());
    }
}
