package br.com.sisa.testsupport;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.sisa.application.ports.out.EnvironmentRepository;
import br.com.sisa.domain.environment.Environment;

public class InMemoryEnvironmentRepository implements EnvironmentRepository {

    private final List<Environment> environments = new ArrayList<>();

    @Override
    public Optional<Environment> findById(UUID id) {
        return environments.stream().filter(environment -> environment.id().equals(id)).findFirst();
    }

    @Override
    public Optional<Environment> findByName(String name) {
        return environments.stream().filter(environment -> environment.name().equalsIgnoreCase(name)).findFirst();
    }

    @Override
    public List<Environment> findAll() {
        return List.copyOf(environments);
    }

    @Override
    public Environment save(Environment environment) {
        environments.removeIf(existing -> existing.id().equals(environment.id()));
        environments.add(environment);
        return environment;
    }

    @Override
    public void deleteById(UUID id) {
        environments.removeIf(existing -> existing.id().equals(id));
    }
}
