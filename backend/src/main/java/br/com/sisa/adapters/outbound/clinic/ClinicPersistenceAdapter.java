package br.com.sisa.adapters.outbound.clinic;

import java.util.Optional;

import org.springframework.stereotype.Component;

import br.com.sisa.application.ports.out.ClinicRepository;
import br.com.sisa.domain.clinic.Clinic;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class ClinicPersistenceAdapter implements ClinicRepository {

    private final ClinicJpaRepository clinicJpaRepository;

    @Override
    public Optional<Clinic> find() {
        return clinicJpaRepository.findAll().stream().findFirst().map(ClinicPersistenceMapper::toDomain);
    }

    @Override
    public Clinic save(Clinic clinic) {
        return ClinicPersistenceMapper.toDomain(clinicJpaRepository.save(ClinicPersistenceMapper.toEntity(clinic)));
    }
}
