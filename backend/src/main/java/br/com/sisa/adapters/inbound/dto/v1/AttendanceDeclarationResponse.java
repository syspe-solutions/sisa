package br.com.sisa.adapters.inbound.dto.v1;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public record AttendanceDeclarationResponse(
        UUID id,
        UUID patientId,
        UUID visitId,
        String issuedByName,
        String issuedByLicenseNumber,
        LocalDate attendanceDate,
        LocalTime attendanceStartTime,
        LocalTime attendanceEndTime,
        String purpose,
        LocalDateTime issuedAt) {
}
