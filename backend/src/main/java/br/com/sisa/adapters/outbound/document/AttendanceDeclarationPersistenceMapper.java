package br.com.sisa.adapters.outbound.document;

import br.com.sisa.domain.document.AttendanceDeclaration;

final class AttendanceDeclarationPersistenceMapper {

    private AttendanceDeclarationPersistenceMapper() {
    }

    static AttendanceDeclarationJpaEntity toEntity(AttendanceDeclaration attendanceDeclaration) {
        return new AttendanceDeclarationJpaEntity(
            attendanceDeclaration.getId(),
            attendanceDeclaration.getPatientId(),
            attendanceDeclaration.getVisitId(),
            attendanceDeclaration.getIssuedByUserId(),
            attendanceDeclaration.getIssuedByName(),
            attendanceDeclaration.getIssuedByLicenseNumber(),
            attendanceDeclaration.getAttendanceDate(),
            attendanceDeclaration.getAttendanceStartTime(),
            attendanceDeclaration.getAttendanceEndTime(),
            attendanceDeclaration.getPurpose(),
            attendanceDeclaration.getIssuedAt());
    }

    static AttendanceDeclaration toDomain(AttendanceDeclarationJpaEntity entity) {
        return AttendanceDeclaration.restore(
            entity.getId(),
            entity.getPatientId(),
            entity.getVisitId(),
            entity.getIssuedByUserId(),
            entity.getIssuedByName(),
            entity.getIssuedByLicenseNumber(),
            entity.getAttendanceDate(),
            entity.getAttendanceStartTime(),
            entity.getAttendanceEndTime(),
            entity.getPurpose(),
            entity.getIssuedAt());
    }
}
