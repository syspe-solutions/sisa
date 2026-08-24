package br.com.sisa.adapters.outbound.reception;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

interface VisitJpaRepository extends JpaRepository<VisitJpaEntity, UUID> {

    Optional<VisitJpaEntity> findByCallCodeAndArrivedAtBetween(
            String callCode, LocalDateTime start, LocalDateTime end);

    List<VisitJpaEntity> findAllByOrderByArrivedAtDesc(Pageable pageable);
}
