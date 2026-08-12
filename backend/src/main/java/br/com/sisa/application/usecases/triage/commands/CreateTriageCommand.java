package br.com.sisa.application.usecases.triage.commands;

import java.time.LocalDateTime;

import br.com.sisa.domain.triage.TriageColor;

public record CreateTriageCommand(
        String patientName,
        String visitNumber,
        Integer age,
        String sex,
        LocalDateTime arrivedAt,
        String chiefComplaint,
        TriageColor riskColor,
        String flowchart,
        String practitionerName,
        String practitionerLicenseNumber) {
}
