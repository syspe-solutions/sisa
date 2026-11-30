package br.com.sisa.adapters.inbound.dto.v1;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record CreatePrescriptionRequest(
        @NotNull UUID patientId,
        UUID visitId,
        @NotEmpty @Valid List<MedicationRequest> medications,
        String instructions) {
}
