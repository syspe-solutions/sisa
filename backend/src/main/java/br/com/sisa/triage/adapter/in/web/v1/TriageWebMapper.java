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
                request.triageColor(),
                request.flowchart(),
                request.professionalName(),
                request.professionalLicenseNumber());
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
                triage.getTriageColor(),
                triage.getFlowchart(),
                triage.getProfessionalName(),
                triage.getProfessionalLicenseNumber(),
                triage.getClassifiedAt());
    }
}
