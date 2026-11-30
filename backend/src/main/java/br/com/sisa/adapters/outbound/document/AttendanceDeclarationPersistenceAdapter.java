package br.com.sisa.adapters.outbound.document;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import br.com.sisa.application.ports.out.AttendanceDeclarationRepository;
import br.com.sisa.domain.document.AttendanceDeclaration;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class AttendanceDeclarationPersistenceAdapter implements AttendanceDeclarationRepository {

    private final AttendanceDeclarationJpaRepository attendanceDeclarationJpaRepository;

    @Override
    public AttendanceDeclaration save(AttendanceDeclaration attendanceDeclaration) {
        AttendanceDeclarationJpaEntity entity = AttendanceDeclarationPersistenceMapper.toEntity(attendanceDeclaration);
        AttendanceDeclarationJpaEntity saved = attendanceDeclarationJpaRepository.save(entity);
        return AttendanceDeclarationPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<AttendanceDeclaration> findById(UUID id) {
        return attendanceDeclarationJpaRepository.findById(id).map(AttendanceDeclarationPersistenceMapper::toDomain);
    }

    @Override
    public List<AttendanceDeclaration> findByPatientId(UUID patientId) {
        return attendanceDeclarationJpaRepository.findByPatientId(patientId).stream()
                .map(AttendanceDeclarationPersistenceMapper::toDomain)
                .toList();
    }
}
