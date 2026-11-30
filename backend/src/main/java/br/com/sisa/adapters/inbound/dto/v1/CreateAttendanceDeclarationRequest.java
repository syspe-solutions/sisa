package br.com.sisa.adapters.inbound.dto.v1;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record CreateAttendanceDeclarationRequest(
        @NotNull UUID patientId,
        UUID visitId,
        @NotNull LocalDate attendanceDate,
        @NotNull LocalTime attendanceStartTime,
        LocalTime attendanceEndTime,
        String purpose) {
}
