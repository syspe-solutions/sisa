package br.com.sisa.application.ports.out;

import java.util.Optional;

import br.com.sisa.domain.clinic.Clinic;

/** The installation serves a single clinic, so there is at most one. */
public interface ClinicRepository {

    Optional<Clinic> find();

    Clinic save(Clinic clinic);
}
