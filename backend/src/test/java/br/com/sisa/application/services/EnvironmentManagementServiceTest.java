package br.com.sisa.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.sisa.application.ports.out.ServiceTypeRepository;
import br.com.sisa.application.usecases.environment.commands.EnvironmentCommand;
import br.com.sisa.domain.environment.DuplicateEnvironmentException;
import br.com.sisa.domain.environment.Environment;
import br.com.sisa.domain.environment.EnvironmentNotFoundException;
import br.com.sisa.domain.environment.EnvironmentType;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.ServiceTypeNotFoundException;
import br.com.sisa.testsupport.InMemoryEnvironmentRepository;

class EnvironmentManagementServiceTest {

    private final ServiceType collection = new ServiceType(UUID.randomUUID(), "COL", "Coleta");

    private final ServiceTypeRepository serviceTypeRepository = new ServiceTypeRepository() {
        @Override
        public Optional<ServiceType> findById(UUID id) {
            return Optional.of(collection).filter(serviceType -> serviceType.id().equals(id));
        }

        @Override
        public Optional<ServiceType> findByCode(String code) {
            return Optional.of(collection).filter(serviceType -> serviceType.code().equals(code));
        }

        @Override
        public List<ServiceType> findAll() {
            return List.of(collection);
        }

        @Override
        public ServiceType save(ServiceType serviceType) {
            return serviceType;
        }

        @Override
        public void deleteById(UUID id) {
        }
    };

    private final InMemoryEnvironmentRepository environmentRepository = new InMemoryEnvironmentRepository();

    private final EnvironmentManagementService service =
            new EnvironmentManagementService(environmentRepository, serviceTypeRepository);

    private EnvironmentCommand command(String name, Set<UUID> serviceTypeIds) {
        return new EnvironmentCommand(name, EnvironmentType.COLLECTION_ROOM, true, serviceTypeIds);
    }

    @Test
    void shouldCreateAnEnvironmentWithTrimmedName() {
        Environment created = service.create(command("  Sala de Coleta 1 ", Set.of(collection.id())));

        assertThat(created.name()).isEqualTo("Sala de Coleta 1");
        assertThat(created.serviceTypeIds()).containsExactly(collection.id());
        assertThat(service.list()).containsExactly(created);
    }

    @Test
    void shouldRejectADuplicateNameIgnoringCase() {
        service.create(command("Consultório 1", Set.of()));

        assertThrows(DuplicateEnvironmentException.class, () -> service.create(command("consultório 1", Set.of())));
    }

    @Test
    void shouldAllowUpdatingAnEnvironmentKeepingItsOwnName() {
        Environment created = service.create(command("Consultório 1", Set.of()));

        Environment updated = service.update(created.id(),
                new EnvironmentCommand("Consultório 1", EnvironmentType.CONSULTATION_ROOM, false, Set.of()));

        assertThat(updated.active()).isFalse();
        assertThat(updated.type()).isEqualTo(EnvironmentType.CONSULTATION_ROOM);
    }

    @Test
    void shouldRejectRenamingToAnotherEnvironmentsName() {
        service.create(command("Consultório 1", Set.of()));
        Environment second = service.create(command("Consultório 2", Set.of()));

        assertThrows(DuplicateEnvironmentException.class,
                () -> service.update(second.id(), command("Consultório 1", Set.of())));
    }

    @Test
    void shouldRejectAnUnknownServiceType() {
        assertThrows(ServiceTypeNotFoundException.class,
                () -> service.create(command("Sala 1", Set.of(UUID.randomUUID()))));
    }

    @Test
    void shouldFailForAnUnknownEnvironment() {
        assertThrows(EnvironmentNotFoundException.class, () -> service.findById(UUID.randomUUID()));
        assertThrows(EnvironmentNotFoundException.class, () -> service.delete(UUID.randomUUID()));
    }

    @Test
    void shouldDeleteAnEnvironment() {
        Environment created = service.create(command("Sala 1", Set.of()));

        service.delete(created.id());

        assertThat(service.list()).isEmpty();
    }
}
