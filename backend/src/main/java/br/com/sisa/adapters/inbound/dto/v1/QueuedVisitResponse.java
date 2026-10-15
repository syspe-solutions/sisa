package br.com.sisa.adapters.inbound.dto.v1;

import java.time.LocalDateTime;
import java.util.UUID;

import br.com.sisa.domain.environment.EnvironmentType;
import br.com.sisa.domain.triage.TriageColor;

public record QueuedVisitResponse(UUID visitId, String callCode, String serviceTypeName, String patientName,
        TriageColor riskColor, EnvironmentType destination, LocalDateTime arrivedAt) {
}
