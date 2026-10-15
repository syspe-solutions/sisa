package br.com.sisa.domain.reception;

import java.time.LocalDateTime;
import java.util.UUID;

import br.com.sisa.domain.environment.EnvironmentType;

/** One step of a visit's journey. {@code environmentId} is set on calls (where the person was
 * called to) and {@code destinationType} on forwards. */
public record VisitMovement(UUID id, UUID visitId, MovementType type, LocalDateTime occurredAt,
        UUID environmentId, EnvironmentType destinationType) {

    public static VisitMovement of(UUID visitId, MovementType type, LocalDateTime occurredAt) {
        return new VisitMovement(UUID.randomUUID(), visitId, type, occurredAt, null, null);
    }

    public static VisitMovement called(UUID visitId, LocalDateTime occurredAt, UUID environmentId) {
        return new VisitMovement(UUID.randomUUID(), visitId, MovementType.CALLED, occurredAt, environmentId, null);
    }

    public static VisitMovement forwarded(UUID visitId, LocalDateTime occurredAt, EnvironmentType destination) {
        return new VisitMovement(UUID.randomUUID(), visitId, MovementType.FORWARDED, occurredAt, null, destination);
    }
}
