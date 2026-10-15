package br.com.sisa.application.usecases.environment.commands;

import java.util.Set;
import java.util.UUID;

import br.com.sisa.domain.environment.EnvironmentType;

public record EnvironmentCommand(String name, EnvironmentType type, boolean active, Set<UUID> serviceTypeIds) {
}
