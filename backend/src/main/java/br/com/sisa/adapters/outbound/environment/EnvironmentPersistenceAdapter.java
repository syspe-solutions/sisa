package br.com.sisa.adapters.outbound.environment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import br.com.sisa.application.ports.out.EnvironmentRepository;
import br.com.sisa.domain.environment.Environment;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class EnvironmentPersistenceAdapter implements EnvironmentRepository {

    private final EnvironmentJpaRepository environmentJpaRepository;

    @Override
    public Optional<Environment> findById(UUID id) {
        return environmentJpaRepository.findById(id).map(EnvironmentPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Environment> findByName(String name) {
        return environmentJpaRepository.findByNameIgnoreCase(name).map(EnvironmentPersistenceMapper::toDomain);
    }

    @Override
    public List<Environment> findAll() {
        return environmentJpaRepository.findAllByOrderByNameAsc().stream()
                .map(EnvironmentPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Environment save(Environment environment) {
        return EnvironmentPersistenceMapper.toDomain(
                environmentJpaRepository.save(EnvironmentPersistenceMapper.toEntity(environment)));
    }

    @Override
    public void deleteById(UUID id) {
        // flush so a foreign-key violation surfaces here instead of at commit time
        environmentJpaRepository.deleteById(id);
        environmentJpaRepository.flush();
    }
}
