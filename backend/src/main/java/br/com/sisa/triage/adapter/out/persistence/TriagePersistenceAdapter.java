package br.com.sisa.triage.adapter.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import br.com.sisa.triage.domain.model.Triage;
import br.com.sisa.triage.domain.port.out.TriageRepository;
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
    public List<Triage> findAll() {
        return triageJpaRepository.findAll().stream()
                .map(TriagePersistenceMapper::toDomain)
                .toList();
    }
}
