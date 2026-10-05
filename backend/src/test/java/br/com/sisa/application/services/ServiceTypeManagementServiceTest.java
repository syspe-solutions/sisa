package br.com.sisa.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import br.com.sisa.application.ports.out.ServiceTypeRepository;
import br.com.sisa.application.usecases.reception.commands.ServiceTypeCommand;
import br.com.sisa.domain.reception.DuplicateServiceTypeException;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.ServiceTypeInUseException;
import br.com.sisa.domain.reception.ServiceTypeNotFoundException;

class ServiceTypeManagementServiceTest {

    private final ServiceTypeRepository repository = mock(ServiceTypeRepository.class);
    private final ServiceTypeManagementService service = new ServiceTypeManagementService(repository);

    private final ServiceType pediatria = new ServiceType(UUID.randomUUID(), "PED", "Pediatria");

    ServiceTypeManagementServiceTest() {
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
        when(repository.findById(pediatria.id())).thenReturn(Optional.of(pediatria));
    }

    @Test
    void shouldCreateWithUppercaseCode() {
        when(repository.findByCode("EXA")).thenReturn(Optional.empty());

        ServiceType created = service.create(new ServiceTypeCommand(" exa ", " Exames "));

        assertThat(created.code()).isEqualTo("EXA");
        assertThat(created.name()).isEqualTo("Exames");
    }

    @Test
    void shouldRejectDuplicateCode() {
        when(repository.findByCode("PED")).thenReturn(Optional.of(pediatria));

        assertThrows(DuplicateServiceTypeException.class,
                () -> service.create(new ServiceTypeCommand("ped", "Outra")));
    }

    @Test
    void shouldRenameButKeepTheCode() {
        ServiceType renamed = service.update(pediatria.id(), new ServiceTypeCommand("IGNORED", "Pediatria Geral"));

        assertThat(renamed.code()).isEqualTo("PED");
        assertThat(renamed.name()).isEqualTo("Pediatria Geral");
    }

    @Test
    void shouldDeleteAnUnusedServiceType() {
        service.delete(pediatria.id());

        verify(repository).deleteById(pediatria.id());
    }

    @Test
    void shouldRefuseToDeleteAServiceTypeThatHasVisits() {
        doThrow(new DataIntegrityViolationException("fk")).when(repository).deleteById(pediatria.id());

        assertThrows(ServiceTypeInUseException.class, () -> service.delete(pediatria.id()));
    }

    @Test
    void shouldThrowWhenServiceTypeDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ServiceTypeNotFoundException.class, () -> service.findById(id));
        assertThrows(ServiceTypeNotFoundException.class, () -> service.delete(id));
    }
}
