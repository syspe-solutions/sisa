package br.com.sisa.application.services;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import br.com.sisa.application.ports.out.EnvironmentRepository;
import br.com.sisa.application.ports.out.ServiceTypeRepository;
import br.com.sisa.application.usecases.environment.EnvironmentManagementUseCase;
import br.com.sisa.application.usecases.environment.commands.EnvironmentCommand;
import br.com.sisa.domain.environment.DuplicateEnvironmentException;
import br.com.sisa.domain.environment.Environment;
import br.com.sisa.domain.environment.EnvironmentInUseException;
import br.com.sisa.domain.environment.EnvironmentNotFoundException;
import br.com.sisa.domain.reception.ServiceTypeNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EnvironmentManagementService implements EnvironmentManagementUseCase {

    private final EnvironmentRepository environmentRepository;
    private final ServiceTypeRepository serviceTypeRepository;

    @Override
    public List<Environment> list() {
        return environmentRepository.findAll();
    }

    @Override
    public Environment findById(UUID id) {
        return environmentRepository.findById(id).orElseThrow(() -> new EnvironmentNotFoundException(id));
    }

    @Override
    public Environment create(EnvironmentCommand command) {
        String name = command.name().trim();
        rejectDuplicateName(name, null);
        return environmentRepository.save(new Environment(UUID.randomUUID(), name, command.type(), command.active(),
                existingServiceTypeIds(command.serviceTypeIds())));
    }

    @Override
    public Environment update(UUID id, EnvironmentCommand command) {
        findById(id);
        String name = command.name().trim();
        rejectDuplicateName(name, id);
        return environmentRepository.save(new Environment(id, name, command.type(), command.active(),
                existingServiceTypeIds(command.serviceTypeIds())));
    }

    @Override
    public void delete(UUID id) {
        Environment environment = findById(id);
        try {
            environmentRepository.deleteById(id);
        } catch (DataIntegrityViolationException referencedByVisits) {
            throw new EnvironmentInUseException(environment.name());
        }
    }

    private void rejectDuplicateName(String name, UUID ownId) {
        environmentRepository.findByName(name)
                .filter(existing -> !existing.id().equals(ownId))
                .ifPresent(existing -> {
                    throw new DuplicateEnvironmentException(name);
                });
    }

    private Set<UUID> existingServiceTypeIds(Set<UUID> serviceTypeIds) {
        Set<UUID> requestedIds = serviceTypeIds == null ? Set.of() : serviceTypeIds;
        requestedIds.forEach(serviceTypeId -> serviceTypeRepository.findById(serviceTypeId)
                .orElseThrow(() -> new ServiceTypeNotFoundException(serviceTypeId.toString())));
        return requestedIds;
    }
}
