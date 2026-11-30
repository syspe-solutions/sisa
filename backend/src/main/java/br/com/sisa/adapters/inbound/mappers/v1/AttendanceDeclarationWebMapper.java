package br.com.sisa.adapters.inbound.mappers.v1;

import br.com.sisa.adapters.inbound.dto.v1.AttendanceDeclarationResponse;
import br.com.sisa.adapters.inbound.dto.v1.CreateAttendanceDeclarationRequest;
import br.com.sisa.application.usecases.document.commands.CreateAttendanceDeclarationCommand;
import br.com.sisa.domain.account.AuthenticatedUser;
import br.com.sisa.domain.document.AttendanceDeclaration;

public final class AttendanceDeclarationWebMapper {

    private AttendanceDeclarationWebMapper() {
    }

    public static CreateAttendanceDeclarationCommand toCommand(
            CreateAttendanceDeclarationRequest request, AuthenticatedUser issuer) {
        return new CreateAttendanceDeclarationCommand(
                request.patientId(),
                request.visitId(),
                issuer.getId(),
                issuer.getName(),
                issuer.getLicenseNumber(),
                request.attendanceDate(),
                request.attendanceStartTime(),
                request.attendanceEndTime(),
                request.purpose());
    }

    public static AttendanceDeclarationResponse toResponse(AttendanceDeclaration attendanceDeclaration) {
        return new AttendanceDeclarationResponse(
                attendanceDeclaration.getId(),
                attendanceDeclaration.getPatientId(),
                attendanceDeclaration.getVisitId(),
                attendanceDeclaration.getIssuedByName(),
                attendanceDeclaration.getIssuedByLicenseNumber(),
                attendanceDeclaration.getAttendanceDate(),
                attendanceDeclaration.getAttendanceStartTime(),
                attendanceDeclaration.getAttendanceEndTime(),
                attendanceDeclaration.getPurpose(),
                attendanceDeclaration.getIssuedAt());
    }
}
