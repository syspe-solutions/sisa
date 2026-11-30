package br.com.sisa.application.usecases.document.commands;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record CreateAttendanceDeclarationCommand(
        UUID patientId,
        UUID visitId,
        UUID issuedByUserId,
        String issuedByName,
        String issuedByLicenseNumber,
        LocalDate attendanceDate,
        LocalTime attendanceStartTime,
        LocalTime attendanceEndTime,
        String purpose) {
}
