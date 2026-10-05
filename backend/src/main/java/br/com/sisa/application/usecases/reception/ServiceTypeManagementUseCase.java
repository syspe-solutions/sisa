package br.com.sisa.application.usecases.reception;

import java.util.UUID;

import br.com.sisa.application.usecases.reception.commands.ServiceTypeCommand;
import br.com.sisa.domain.reception.ServiceType;

public interface ServiceTypeManagementUseCase {

    ServiceType findById(UUID id);

    ServiceType create(ServiceTypeCommand command);

    ServiceType update(UUID id, ServiceTypeCommand command);

    /** Fails with a conflict when visits already reference the service type. */
    void delete(UUID id);
}
