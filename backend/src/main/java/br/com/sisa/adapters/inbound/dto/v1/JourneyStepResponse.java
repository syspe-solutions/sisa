package br.com.sisa.adapters.inbound.dto.v1;

import java.time.LocalDateTime;
import java.util.UUID;

import br.com.sisa.domain.environment.EnvironmentType;
import br.com.sisa.domain.reception.MovementType;

public record JourneyStepResponse(MovementType type, LocalDateTime occurredAt, UUID environmentId,
        String environmentName, EnvironmentType destination, long secondsSincePrevious) {
}
