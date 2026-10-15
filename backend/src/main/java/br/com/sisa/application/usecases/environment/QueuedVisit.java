package br.com.sisa.application.usecases.environment;

import java.time.LocalDateTime;
import java.util.UUID;

import br.com.sisa.domain.environment.EnvironmentType;
import br.com.sisa.domain.triage.TriageColor;

/** A waiting visit as shown in an environment's queue; {@code riskColor} is null until triaged. */
public record QueuedVisit(UUID visitId, String callCode, String serviceTypeName, String patientName,
        TriageColor riskColor, EnvironmentType destinationType, LocalDateTime arrivedAt) {
}
