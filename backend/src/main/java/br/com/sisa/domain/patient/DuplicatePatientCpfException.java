package br.com.sisa.domain.patient;

import br.com.sisa.domain.exception.ConflictException;

public class DuplicatePatientCpfException extends ConflictException {

    public DuplicatePatientCpfException(String cpf) {
        super("Já existe um paciente com o CPF " + cpf);
    }
}
