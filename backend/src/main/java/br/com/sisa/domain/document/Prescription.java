package br.com.sisa.domain.document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

/** A medical prescription (receita) issued by a practitioner for a patient. */
@Getter
public class Prescription {

    private final UUID id;
    private final UUID patientId;
    private final UUID visitId;
    private final UUID issuedByUserId;
    private final String issuedByName;
    private final String issuedByLicenseNumber;
    private final List<Medication> medications;
    private final String instructions;
    private final LocalDateTime issuedAt;

    @Builder(access = AccessLevel.PRIVATE)
    private Prescription(UUID id, UUID patientId, UUID visitId, UUID issuedByUserId, String issuedByName,
            String issuedByLicenseNumber, List<Medication> medications, String instructions,
            LocalDateTime issuedAt) {
        this.id = id;
        this.patientId = patientId;
        this.visitId = visitId;
        this.issuedByUserId = issuedByUserId;
        this.issuedByName = issuedByName;
        this.issuedByLicenseNumber = issuedByLicenseNumber;
        this.medications = medications;
        this.instructions = instructions;
        this.issuedAt = issuedAt;
    }

    public static Prescription issue(UUID patientId, UUID visitId, UUID issuedByUserId, String issuedByName,
            String issuedByLicenseNumber, List<Medication> medications, String instructions) {
        return Prescription.builder()
                .id(UUID.randomUUID())
                .patientId(patientId)
                .visitId(visitId)
                .issuedByUserId(issuedByUserId)
                .issuedByName(issuedByName)
                .issuedByLicenseNumber(issuedByLicenseNumber)
                .medications(medications)
                .instructions(instructions)
                .issuedAt(LocalDateTime.now())
                .build();
    }

    public static Prescription restore(UUID id, UUID patientId, UUID visitId, UUID issuedByUserId,
            String issuedByName, String issuedByLicenseNumber, List<Medication> medications, String instructions,
            LocalDateTime issuedAt) {
        return Prescription.builder()
                .id(id)
                .patientId(patientId)
                .visitId(visitId)
                .issuedByUserId(issuedByUserId)
                .issuedByName(issuedByName)
                .issuedByLicenseNumber(issuedByLicenseNumber)
                .medications(medications)
                .instructions(instructions)
                .issuedAt(issuedAt)
                .build();
    }
}
