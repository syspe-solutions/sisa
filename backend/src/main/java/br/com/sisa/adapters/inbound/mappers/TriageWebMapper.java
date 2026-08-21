package br.com.sisa.adapters.inbound.mappers;

import br.com.sisa.adapters.inbound.dto.CreateTriageRequest;
import br.com.sisa.adapters.inbound.dto.TriageResponse;
import br.com.sisa.application.usecases.triage.commands.CreateTriageCommand;
import br.com.sisa.domain.triage.Triage;

public final class TriageWebMapper {

    private TriageWebMapper() {
    }

    public static CreateTriageCommand toCommand(CreateTriageRequest request) {
        return new CreateTriageCommand(
                request.visitId(),
                request.chiefComplaint(),
                request.riskColor(),
                request.flowchart(),
                request.practitionerName(),
                request.practitionerLicenseNumber());
    }

    public static TriageResponse toResponse(Triage triage) {
        return new TriageResponse(
                triage.getId(),
                triage.getVisitId(),
                triage.getChiefComplaint(),
                triage.getRiskColor(),
                triage.getFlowchart(),
                triage.getPractitionerName(),
                triage.getPractitionerLicenseNumber(),
                triage.getClassifiedAt());
    }
}
