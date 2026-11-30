package br.com.sisa.domain.document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

/** A declaration (declaração de comparecimento) proving a patient was seen at the clinic. */
@Getter
public class AttendanceDeclaration {

    private final UUID id;
    private final UUID patientId;
    private final UUID visitId;
    private final UUID issuedByUserId;
    private final String issuedByName;
    private final String issuedByLicenseNumber;
    private final LocalDate attendanceDate;
    private final LocalTime attendanceStartTime;
    private final LocalTime attendanceEndTime;
    private final String purpose;
    private final LocalDateTime issuedAt;

    @Builder(access = AccessLevel.PRIVATE)
    private AttendanceDeclaration(UUID id, UUID patientId, UUID visitId, UUID issuedByUserId, String issuedByName,
            String issuedByLicenseNumber, LocalDate attendanceDate, LocalTime attendanceStartTime,
            LocalTime attendanceEndTime, String purpose, LocalDateTime issuedAt) {
        this.id = id;
        this.patientId = patientId;
        this.visitId = visitId;
        this.issuedByUserId = issuedByUserId;
        this.issuedByName = issuedByName;
        this.issuedByLicenseNumber = issuedByLicenseNumber;
        this.attendanceDate = attendanceDate;
        this.attendanceStartTime = attendanceStartTime;
        this.attendanceEndTime = attendanceEndTime;
        this.purpose = purpose;
        this.issuedAt = issuedAt;
    }

    public static AttendanceDeclaration issue(UUID patientId, UUID visitId, UUID issuedByUserId,
            String issuedByName, String issuedByLicenseNumber, LocalDate attendanceDate,
            LocalTime attendanceStartTime, LocalTime attendanceEndTime, String purpose) {
        return AttendanceDeclaration.builder()
                .id(UUID.randomUUID())
                .patientId(patientId)
                .visitId(visitId)
                .issuedByUserId(issuedByUserId)
                .issuedByName(issuedByName)
                .issuedByLicenseNumber(issuedByLicenseNumber)
                .attendanceDate(attendanceDate)
                .attendanceStartTime(attendanceStartTime)
                .attendanceEndTime(attendanceEndTime)
                .purpose(purpose)
                .issuedAt(LocalDateTime.now())
                .build();
    }

    public static AttendanceDeclaration restore(UUID id, UUID patientId, UUID visitId, UUID issuedByUserId,
            String issuedByName, String issuedByLicenseNumber, LocalDate attendanceDate,
            LocalTime attendanceStartTime, LocalTime attendanceEndTime, String purpose, LocalDateTime issuedAt) {
        return AttendanceDeclaration.builder()
                .id(id)
                .patientId(patientId)
                .visitId(visitId)
                .issuedByUserId(issuedByUserId)
                .issuedByName(issuedByName)
                .issuedByLicenseNumber(issuedByLicenseNumber)
                .attendanceDate(attendanceDate)
                .attendanceStartTime(attendanceStartTime)
                .attendanceEndTime(attendanceEndTime)
                .purpose(purpose)
                .issuedAt(issuedAt)
                .build();
    }
}
