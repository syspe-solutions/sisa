package br.com.sisa.testsupport;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.sisa.application.ports.out.AttendanceDeclarationRepository;
import br.com.sisa.domain.document.AttendanceDeclaration;

public class InMemoryAttendanceDeclarationRepository implements AttendanceDeclarationRepository {

    private final List<AttendanceDeclaration> attendanceDeclarations = new ArrayList<>();

    @Override
    public AttendanceDeclaration save(AttendanceDeclaration attendanceDeclaration) {
        attendanceDeclarations.add(attendanceDeclaration);
        return attendanceDeclaration;
    }

    @Override
    public Optional<AttendanceDeclaration> findById(UUID id) {
        return attendanceDeclarations.stream()
                .filter(attendanceDeclaration -> attendanceDeclaration.getId().equals(id))
                .findFirst();
    }

    @Override
    public List<AttendanceDeclaration> findByPatientId(UUID patientId) {
        return attendanceDeclarations.stream()
                .filter(attendanceDeclaration -> attendanceDeclaration.getPatientId().equals(patientId))
                .toList();
    }
}
