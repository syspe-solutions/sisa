package br.com.sisa.adapters.outbound.document;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface PrescriptionJpaRepository extends JpaRepository<PrescriptionJpaEntity, UUID> {

    List<PrescriptionJpaEntity> findByPatientId(UUID patientId);
}
