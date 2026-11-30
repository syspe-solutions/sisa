package br.com.sisa.domain.document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

/** A medical certificate (atestado) excusing a patient from activities for a number of days. */
@Getter
public class MedicalCertificate {

    private final UUID id;
    private final UUID patientId;
    private final UUID visitId;
    private final UUID issuedByUserId;
    private final String issuedByName;
    private final String issuedByLicenseNumber;
    private final String reason;
    private final String cidCode;
    private final Integer restDays;
    private final LocalDate restStartDate;
    private final LocalDateTime issuedAt;

    @Builder(access = AccessLevel.PRIVATE)
    private MedicalCertificate(UUID id, UUID patientId, UUID visitId, UUID issuedByUserId, String issuedByName,
            String issuedByLicenseNumber, String reason, String cidCode, Integer restDays, LocalDate restStartDate,
            LocalDateTime issuedAt) {
        this.id = id;
        this.patientId = patientId;
        this.visitId = visitId;
        this.issuedByUserId = issuedByUserId;
        this.issuedByName = issuedByName;
        this.issuedByLicenseNumber = issuedByLicenseNumber;
        this.reason = reason;
        this.cidCode = cidCode;
        this.restDays = restDays;
        this.restStartDate = restStartDate;
        this.issuedAt = issuedAt;
    }

    public static MedicalCertificate issue(UUID patientId, UUID visitId, UUID issuedByUserId, String issuedByName,
            String issuedByLicenseNumber, String reason, String cidCode, Integer restDays, LocalDate restStartDate) {
        return MedicalCertificate.builder()
                .id(UUID.randomUUID())
                .patientId(patientId)
                .visitId(visitId)
                .issuedByUserId(issuedByUserId)
                .issuedByName(issuedByName)
                .issuedByLicenseNumber(issuedByLicenseNumber)
                .reason(reason)
                .cidCode(cidCode)
                .restDays(restDays)
                .restStartDate(restStartDate)
                .issuedAt(LocalDateTime.now())
                .build();
    }

    public static MedicalCertificate restore(UUID id, UUID patientId, UUID visitId, UUID issuedByUserId,
            String issuedByName, String issuedByLicenseNumber, String reason, String cidCode, Integer restDays,
            LocalDate restStartDate, LocalDateTime issuedAt) {
        return MedicalCertificate.builder()
                .id(id)
                .patientId(patientId)
                .visitId(visitId)
                .issuedByUserId(issuedByUserId)
                .issuedByName(issuedByName)
                .issuedByLicenseNumber(issuedByLicenseNumber)
                .reason(reason)
                .cidCode(cidCode)
                .restDays(restDays)
                .restStartDate(restStartDate)
                .issuedAt(issuedAt)
                .build();
    }
}
