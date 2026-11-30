package br.com.sisa.testsupport;

import java.util.Optional;

import br.com.sisa.application.ports.out.ClinicRepository;
import br.com.sisa.domain.clinic.Clinic;

public class InMemoryClinicRepository implements ClinicRepository {

    private Clinic clinic;

    @Override
    public Optional<Clinic> find() {
        return Optional.ofNullable(clinic);
    }

    @Override
    public Clinic save(Clinic clinic) {
        this.clinic = clinic;
        return clinic;
    }
}
