package br.com.sisa.adapters.outbound.reception;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.sisa.domain.reception.VisitStatus;

interface VisitJpaRepository extends JpaRepository<VisitJpaEntity, UUID> {

    Optional<VisitJpaEntity> findByCallCodeAndArrivedAtBetween(
            String callCode, LocalDateTime start, LocalDateTime end);

    @Query("select v.callCode from VisitJpaEntity v where v.arrivedAt >= :start and v.arrivedAt < :end")
    List<String> findCallCodesBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    List<VisitJpaEntity> findByPatientIdOrderByArrivedAtDesc(UUID patientId);

    List<VisitJpaEntity> findAllByOrderByArrivedAtDesc(Pageable pageable);

    List<VisitJpaEntity> findByServiceTypeIdAndStatusOrderByArrivedAtAsc(UUID serviceTypeId, VisitStatus status);

    List<VisitJpaEntity> findByServiceTypeIdAndStatusAndPatientIdIsNotNullOrderByCalledAtDesc(
            UUID serviceTypeId, VisitStatus status, Pageable pageable);

    List<VisitJpaEntity> findByServiceTypeIdAndStatusAndPatientIdIsNullOrderByCalledAtDesc(
            UUID serviceTypeId, VisitStatus status, Pageable pageable);
}
