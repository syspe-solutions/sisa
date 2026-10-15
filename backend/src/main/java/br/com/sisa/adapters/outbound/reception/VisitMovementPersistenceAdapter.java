package br.com.sisa.adapters.outbound.reception;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;

import br.com.sisa.application.ports.out.VisitMovementRepository;
import br.com.sisa.domain.reception.VisitMovement;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class VisitMovementPersistenceAdapter implements VisitMovementRepository {

    private final VisitMovementJpaRepository visitMovementJpaRepository;

    @Override
    public VisitMovement save(VisitMovement movement) {
        VisitMovementJpaEntity saved = visitMovementJpaRepository.save(new VisitMovementJpaEntity(
                movement.id(), movement.visitId(), movement.type(), movement.occurredAt(),
                movement.environmentId(), movement.destinationType()));
        return toDomain(saved);
    }

    @Override
    public List<VisitMovement> findByVisitId(UUID visitId) {
        return visitMovementJpaRepository.findByVisitIdOrderByOccurredAtAsc(visitId).stream()
                .map(VisitMovementPersistenceAdapter::toDomain)
                .toList();
    }

    private static VisitMovement toDomain(VisitMovementJpaEntity entity) {
        return new VisitMovement(entity.getId(), entity.getVisitId(), entity.getType(), entity.getOccurredAt(),
                entity.getEnvironmentId(), entity.getDestinationType());
    }
}
