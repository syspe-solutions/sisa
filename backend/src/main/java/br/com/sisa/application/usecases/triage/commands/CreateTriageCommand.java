package br.com.sisa.application.usecases.triage.commands;

import java.util.UUID;

import br.com.sisa.domain.triage.TriageColor;

public record CreateTriageCommand(
        UUID visitId,
        String chiefComplaint,
        TriageColor riskColor,
        String flowchart,
        String practitionerName,
        String practitionerLicenseNumber) {
}
