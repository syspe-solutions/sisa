package br.com.sisa.adapters.inbound.dto.v1;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PrescriptionResponse(
        UUID id,
        UUID patientId,
        UUID visitId,
        String issuedByName,
        String issuedByLicenseNumber,
        List<MedicationResponse> medications,
        String instructions,
        LocalDateTime issuedAt) {
}
