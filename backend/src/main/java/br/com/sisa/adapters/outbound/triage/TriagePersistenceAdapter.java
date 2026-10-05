package br.com.sisa.adapters.outbound.triage;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import br.com.sisa.application.ports.out.TriageRepository;
import br.com.sisa.domain.triage.Triage;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class TriagePersistenceAdapter implements TriageRepository {

    private final TriageJpaRepository triageJpaRepository;

    @Override
    public Triage save(Triage triage) {
        TriageJpaEntity entity = TriagePersistenceMapper.toEntity(triage);
        TriageJpaEntity saved = triageJpaRepository.save(entity);
        return TriagePersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<Triage> findById(UUID id) {
        return triageJpaRepository.findById(id).map(TriagePersistenceMapper::toDomain);
    }

    @Override
    public Optional<Triage> findByVisitId(UUID visitId) {
        return triageJpaRepository.findFirstByVisitIdOrderByClassifiedAtDesc(visitId).map(TriagePersistenceMapper::toDomain);
    }

    @Override
    public List<Triage> findAll() {
        return triageJpaRepository.findAll().stream()
                .map(TriagePersistenceMapper::toDomain)
                .toList();
    }
}
