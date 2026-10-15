package br.com.sisa.application.services;

import java.util.UUID;

import org.springframework.stereotype.Service;

import br.com.sisa.application.ports.out.ClinicRepository;
import br.com.sisa.application.usecases.clinic.ClinicManagementUseCase;
import br.com.sisa.application.usecases.clinic.commands.ClinicCommand;
import br.com.sisa.domain.clinic.Clinic;
import br.com.sisa.domain.clinic.ClinicNotConfiguredException;
import br.com.sisa.domain.clinic.Cnes;
import br.com.sisa.domain.clinic.Cnpj;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClinicService implements ClinicManagementUseCase {

    private final ClinicRepository clinicRepository;

    @Override
    public Clinic get() {
        return clinicRepository.find().orElseThrow(ClinicNotConfiguredException::new);
    }

    @Override
    public Clinic update(ClinicCommand command) {
        UUID id = clinicRepository.find().map(Clinic::id).orElseGet(UUID::randomUUID);
        return clinicRepository.save(new Clinic(id, command.name().trim(),
                Cnpj.normalizeOptional(command.cnpj()), Cnes.normalizeOptional(command.cnes())));
    }
}
