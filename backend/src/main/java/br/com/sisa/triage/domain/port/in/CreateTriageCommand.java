package br.com.sisa.triage.domain.port.in;

import java.time.LocalDateTime;

import br.com.sisa.triage.domain.model.TriageColor;

public record CreateTriageCommand(
        String patientName,
        String visitNumber,
        Integer age,
        String sex,
        LocalDateTime arrivedAt,
        String chiefComplaint,
        TriageColor triageColor,
        String flowchart,
        String professionalName,
        String professionalLicenseNumber) {
}
