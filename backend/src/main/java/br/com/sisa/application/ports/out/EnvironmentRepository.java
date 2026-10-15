package br.com.sisa.application.ports.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.sisa.domain.environment.Environment;

public interface EnvironmentRepository {

    Optional<Environment> findById(UUID id);

    Optional<Environment> findByName(String name);

    List<Environment> findAll();

    Environment save(Environment environment);

    void deleteById(UUID id);
}
