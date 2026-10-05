package br.com.sisa.adapters.outbound.triage;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface TriageJpaRepository extends JpaRepository<TriageJpaEntity, UUID> {

    // A visit can be re-classified (the record is reopened and signed again), so the latest one wins.
    Optional<TriageJpaEntity> findFirstByVisitIdOrderByClassifiedAtDesc(UUID visitId);
}
