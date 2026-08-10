package br.com.sisa.triage.adapter.out.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface TriageJpaRepository extends JpaRepository<TriageJpaEntity, UUID> {
}
