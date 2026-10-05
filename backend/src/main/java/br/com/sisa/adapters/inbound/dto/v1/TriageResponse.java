package br.com.sisa.adapters.inbound.dto.v1;

import java.time.LocalDateTime;
import java.util.UUID;

import br.com.sisa.domain.triage.TriageColor;

public record TriageResponse(
        UUID id,
        UUID visitId,
        String chiefComplaint,
        TriageColor riskColor,
        String flowchart,
        String practitionerName,
        String practitionerLicenseNumber,
        LocalDateTime classifiedAt) {
}
