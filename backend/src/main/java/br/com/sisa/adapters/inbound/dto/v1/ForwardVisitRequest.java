package br.com.sisa.adapters.inbound.dto.v1;

import br.com.sisa.domain.environment.EnvironmentType;
import jakarta.validation.constraints.NotNull;

public record ForwardVisitRequest(@NotNull EnvironmentType destination) {
}
