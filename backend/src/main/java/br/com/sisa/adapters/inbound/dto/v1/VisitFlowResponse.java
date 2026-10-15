package br.com.sisa.adapters.inbound.dto.v1;

import java.util.UUID;

import br.com.sisa.domain.environment.EnvironmentType;
import br.com.sisa.domain.reception.VisitStatus;

public record VisitFlowResponse(UUID id, String callCode, VisitStatus status, EnvironmentType destination,
        UUID calledEnvironmentId, String patientName) {
}
