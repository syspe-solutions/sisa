package br.com.sisa.adapters.outbound.reception;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import br.com.sisa.application.ports.out.ServiceTypeRepository;
import br.com.sisa.domain.reception.ServiceType;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class ServiceTypePersistenceAdapter implements ServiceTypeRepository {

    private final ServiceTypeJpaRepository serviceTypeJpaRepository;

    @Override
    public Optional<ServiceType> findById(UUID id) {
        return serviceTypeJpaRepository.findById(id).map(ServiceTypePersistenceMapper::toDomain);
    }

    @Override
    public Optional<ServiceType> findByCode(String code) {
        return serviceTypeJpaRepository.findByCode(code).map(ServiceTypePersistenceMapper::toDomain);
    }

    @Override
    public List<ServiceType> findAll() {
        return serviceTypeJpaRepository.findAll().stream()
                .map(ServiceTypePersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public ServiceType save(ServiceType serviceType) {
        return ServiceTypePersistenceMapper.toDomain(
                serviceTypeJpaRepository.save(ServiceTypePersistenceMapper.toEntity(serviceType)));
    }

    @Override
    public void deleteById(UUID id) {
        // flush so a foreign-key violation surfaces here instead of at commit time
        serviceTypeJpaRepository.deleteById(id);
        serviceTypeJpaRepository.flush();
    }
}
