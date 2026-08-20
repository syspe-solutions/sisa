package br.com.sisa.adapters.outbound.reception;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface VisitJpaRepository extends JpaRepository<VisitJpaEntity, UUID> {

    int countByServiceTypeIdAndArrivedAtBetween(UUID serviceTypeId, LocalDateTime start, LocalDateTime end);
}
