package br.com.sisa.application.ports.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.sisa.domain.reception.ServiceType;

public interface ServiceTypeRepository {

    Optional<ServiceType> findById(UUID id);

    Optional<ServiceType> findByCode(String code);

    List<ServiceType> findAll();

    ServiceType save(ServiceType serviceType);

    void deleteById(UUID id);
}
