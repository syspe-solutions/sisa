package br.com.sisa.adapters.inbound.mappers.v1;

import java.util.Set;

import br.com.sisa.adapters.inbound.dto.v1.CreateEnvironmentRequest;
import br.com.sisa.adapters.inbound.dto.v1.EnvironmentResponse;
import br.com.sisa.adapters.inbound.dto.v1.UpdateEnvironmentRequest;
import br.com.sisa.application.usecases.environment.commands.EnvironmentCommand;
import br.com.sisa.domain.environment.Environment;

public final class EnvironmentWebMapper {

    private EnvironmentWebMapper() {
    }

    public static EnvironmentCommand toCommand(CreateEnvironmentRequest request) {
        return new EnvironmentCommand(request.name(), request.type(), true, orEmpty(request.serviceTypeIds()));
    }

    public static EnvironmentCommand toCommand(UpdateEnvironmentRequest request) {
        return new EnvironmentCommand(request.name(), request.type(), request.active(),
                orEmpty(request.serviceTypeIds()));
    }

    public static EnvironmentResponse toResponse(Environment environment) {
        return new EnvironmentResponse(environment.id(), environment.name(), environment.type(),
                environment.active(), environment.serviceTypeIds());
    }

    private static <T> Set<T> orEmpty(Set<T> values) {
        return values == null ? Set.of() : values;
    }
}
