package br.com.sisa.adapters.inbound.mappers.v1;

import br.com.sisa.adapters.inbound.dto.v1.PatientRequest;
import br.com.sisa.adapters.inbound.dto.v1.PatientResponse;
import br.com.sisa.application.usecases.patient.commands.PatientCommand;
import br.com.sisa.domain.patient.Patient;

public final class PatientWebMapper {

    private PatientWebMapper() {
    }

    public static PatientCommand toCommand(PatientRequest request) {
        return new PatientCommand(request.cpf(), request.patientName(), request.age(), request.sex());
    }

    public static PatientResponse toResponse(Patient patient) {
        return new PatientResponse(
                patient.getId(), patient.getCpf(), patient.getPatientName(), patient.getAge(), patient.getSex());
    }
}
