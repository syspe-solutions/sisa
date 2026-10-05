package br.com.sisa.domain.reception;

import br.com.sisa.domain.exception.ConflictException;

public class DuplicateServiceTypeException extends ConflictException {

    public DuplicateServiceTypeException(String code) {
        super("Já existe um tipo de atendimento com o código " + code);
    }
}
