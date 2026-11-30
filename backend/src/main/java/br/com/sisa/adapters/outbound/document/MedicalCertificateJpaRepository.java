package br.com.sisa.adapters.outbound.document;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface MedicalCertificateJpaRepository extends JpaRepository<MedicalCertificateJpaEntity, UUID> {

    List<MedicalCertificateJpaEntity> findByPatientId(UUID patientId);
}
