package br.com.sisa.application.ports.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.sisa.domain.document.AttendanceDeclaration;

public interface AttendanceDeclarationRepository {

    AttendanceDeclaration save(AttendanceDeclaration attendanceDeclaration);

    Optional<AttendanceDeclaration> findById(UUID id);

    List<AttendanceDeclaration> findByPatientId(UUID patientId);
}
