package br.com.sisa.adapters.outbound.document;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface AttendanceDeclarationJpaRepository extends JpaRepository<AttendanceDeclarationJpaEntity, UUID> {

    List<AttendanceDeclarationJpaEntity> findByPatientId(UUID patientId);
}
