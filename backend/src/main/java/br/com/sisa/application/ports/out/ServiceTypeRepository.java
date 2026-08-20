package br.com.sisa.application.ports.out;

import java.util.List;
import java.util.Optional;

import br.com.sisa.domain.reception.ServiceType;

public interface ServiceTypeRepository {

    Optional<ServiceType> findByCode(String code);

    List<ServiceType> findAll();
}
