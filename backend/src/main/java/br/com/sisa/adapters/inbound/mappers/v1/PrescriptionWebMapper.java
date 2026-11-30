package br.com.sisa.adapters.inbound.mappers.v1;

import br.com.sisa.adapters.inbound.dto.v1.CreatePrescriptionRequest;
import br.com.sisa.adapters.inbound.dto.v1.MedicationRequest;
import br.com.sisa.adapters.inbound.dto.v1.MedicationResponse;
import br.com.sisa.adapters.inbound.dto.v1.PrescriptionResponse;
import br.com.sisa.application.usecases.document.commands.CreatePrescriptionCommand;
import br.com.sisa.application.usecases.document.commands.MedicationCommand;
import br.com.sisa.domain.account.AuthenticatedUser;
import br.com.sisa.domain.document.Medication;
import br.com.sisa.domain.document.Prescription;

public final class PrescriptionWebMapper {

    private PrescriptionWebMapper() {
    }

    public static CreatePrescriptionCommand toCommand(CreatePrescriptionRequest request, AuthenticatedUser issuer) {
        return new CreatePrescriptionCommand(
                request.patientId(),
                request.visitId(),
                issuer.getId(),
                issuer.getName(),
                issuer.getLicenseNumber(),
                request.medications().stream().map(PrescriptionWebMapper::toCommand).toList(),
                request.instructions());
    }

    private static MedicationCommand toCommand(MedicationRequest request) {
        return new MedicationCommand(request.name(), request.dosage(), request.instructions());
    }

    public static PrescriptionResponse toResponse(Prescription prescription) {
        return new PrescriptionResponse(
                prescription.getId(),
                prescription.getPatientId(),
                prescription.getVisitId(),
                prescription.getIssuedByName(),
                prescription.getIssuedByLicenseNumber(),
                prescription.getMedications().stream().map(PrescriptionWebMapper::toResponse).toList(),
                prescription.getInstructions(),
                prescription.getIssuedAt());
    }

    private static MedicationResponse toResponse(Medication medication) {
        return new MedicationResponse(medication.name(), medication.dosage(), medication.instructions());
    }
}
