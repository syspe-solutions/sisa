package br.com.sisa.adapters.inbound.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import br.com.sisa.domain.triage.TriageColor;

public record TriageResponse(
        UUID id,
        String patientName,
        String visitNumber,
        Integer age,
        String sex,
        LocalDateTime arrivedAt,
        String chiefComplaint,
        TriageColor riskColor,
        String flowchart,
        String practitionerName,
        String practitionerLicenseNumber,
        LocalDateTime classifiedAt) {
}
