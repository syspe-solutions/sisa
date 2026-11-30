package br.com.sisa.application.usecases.document.commands;

import java.util.List;
import java.util.UUID;

public record CreatePrescriptionCommand(
        UUID patientId,
        UUID visitId,
        UUID issuedByUserId,
        String issuedByName,
        String issuedByLicenseNumber,
        List<MedicationCommand> medications,
        String instructions) {
}
