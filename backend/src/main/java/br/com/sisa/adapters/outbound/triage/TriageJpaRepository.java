package br.com.sisa.adapters.outbound.triage;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface TriageJpaRepository extends JpaRepository<TriageJpaEntity, UUID> {
}
