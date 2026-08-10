package br.com.sisa.triage.adapter.in.web.v1;

import br.com.sisa.triage.adapter.in.web.v1.dto.CreateTriageRequest;
import br.com.sisa.triage.adapter.in.web.v1.dto.TriageResponse;
import br.com.sisa.triage.domain.model.Triage;
import br.com.sisa.triage.domain.port.in.CreateTriageCommand;

final class TriageWebMapper {

    private TriageWebMapper() {
    }

    static CreateTriageCommand toCommand(CreateTriageRequest request) {
        return new CreateTriageCommand(
                request.patientName(),
                request.visitNumber(),
                request.age(),
                request.sex(),
                request.arrivedAt(),
                request.chiefComplaint(),
                request.riskColor(),
                request.flowchart(),
                request.practitionerName(),
                request.practitionerLicenseNumber());
    }

    static TriageResponse toResponse(Triage triage) {
        return new TriageResponse(
                triage.getId(),
                triage.getPatientName(),
                triage.getVisitNumber(),
                triage.getAge(),
                triage.getSex(),
                triage.getArrivedAt(),
                triage.getChiefComplaint(),
                triage.getRiskColor(),
                triage.getFlowchart(),
                triage.getPractitionerName(),
                triage.getPractitionerLicenseNumber(),
                triage.getClassifiedAt());
    }
}
