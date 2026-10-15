package br.com.sisa.application.usecases.reception;

import java.time.LocalDateTime;
import java.util.UUID;

import br.com.sisa.domain.environment.EnvironmentType;
import br.com.sisa.domain.reception.MovementType;

/** A step of a visit's journey; {@code secondsSincePrevious} is 0 for the first one. */
public record JourneyStep(MovementType type, LocalDateTime occurredAt, UUID environmentId, String environmentName,
        EnvironmentType destinationType, long secondsSincePrevious) {
}
