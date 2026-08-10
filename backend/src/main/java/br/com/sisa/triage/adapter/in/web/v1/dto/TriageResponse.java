package br.com.sisa.triage.adapter.in.web.v1.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import br.com.sisa.triage.domain.model.TriageColor;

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
