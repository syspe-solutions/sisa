package br.com.sisa.testsupport;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.sisa.application.ports.out.ServiceTypeRepository;
import br.com.sisa.domain.reception.ServiceType;

public class InMemoryServiceTypeRepository implements ServiceTypeRepository {

    private final List<ServiceType> serviceTypes = new ArrayList<>();

    @Override
    public Optional<ServiceType> findById(UUID id) {
        return serviceTypes.stream().filter(serviceType -> serviceType.id().equals(id)).findFirst();
    }

    @Override
    public Optional<ServiceType> findByCode(String code) {
        return serviceTypes.stream().filter(serviceType -> serviceType.code().equals(code)).findFirst();
    }

    @Override
    public List<ServiceType> findAll() {
        return List.copyOf(serviceTypes);
    }

    @Override
    public ServiceType save(ServiceType serviceType) {
        serviceTypes.removeIf(existing -> existing.id().equals(serviceType.id()));
        serviceTypes.add(serviceType);
        return serviceType;
    }

    @Override
    public void deleteById(UUID id) {
        serviceTypes.removeIf(existing -> existing.id().equals(id));
    }
}
