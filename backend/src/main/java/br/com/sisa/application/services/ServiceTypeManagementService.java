package br.com.sisa.application.services;

import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import br.com.sisa.application.ports.out.ServiceTypeRepository;
import br.com.sisa.application.usecases.reception.ServiceTypeManagementUseCase;
import br.com.sisa.application.usecases.reception.commands.ServiceTypeCommand;
import br.com.sisa.domain.reception.DuplicateServiceTypeException;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.ServiceTypeInUseException;
import br.com.sisa.domain.reception.ServiceTypeNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ServiceTypeManagementService implements ServiceTypeManagementUseCase {

    private final ServiceTypeRepository serviceTypeRepository;

    @Override
    public ServiceType findById(UUID id) {
        return serviceTypeRepository.findById(id)
                .orElseThrow(() -> new ServiceTypeNotFoundException(id.toString()));
    }

    @Override
    public ServiceType create(ServiceTypeCommand command) {
        String code = command.code().trim().toUpperCase();
        if (serviceTypeRepository.findByCode(code).isPresent()) {
            throw new DuplicateServiceTypeException(code);
        }
        return serviceTypeRepository.save(new ServiceType(UUID.randomUUID(), code, command.name().trim()));
    }

    @Override
    public ServiceType update(UUID id, ServiceTypeCommand command) {
        ServiceType current = findById(id);
        return serviceTypeRepository.save(new ServiceType(current.id(), current.code(), command.name().trim()));
    }

    @Override
    public void delete(UUID id) {
        ServiceType serviceType = findById(id);
        try {
            serviceTypeRepository.deleteById(id);
        } catch (DataIntegrityViolationException referencedByVisits) {
            throw new ServiceTypeInUseException(serviceType.code());
        }
    }
}
