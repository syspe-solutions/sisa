package br.com.sisa.application.services;

import java.util.List;

import org.springframework.stereotype.Service;

import br.com.sisa.application.ports.out.ServiceTypeRepository;
import br.com.sisa.application.usecases.reception.ListServiceTypesUseCase;
import br.com.sisa.domain.reception.ServiceType;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ServiceTypeQueryService implements ListServiceTypesUseCase {

    private final ServiceTypeRepository serviceTypeRepository;

    @Override
    public List<ServiceType> list() {
        return serviceTypeRepository.findAll();
    }
}
