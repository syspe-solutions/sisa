package br.com.sisa.adapters.outbound.reception;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface VisitMovementJpaRepository extends JpaRepository<VisitMovementJpaEntity, UUID> {

    List<VisitMovementJpaEntity> findByVisitIdOrderByOccurredAtAsc(UUID visitId);
}
