package br.com.sisa.domain.reception;

import br.com.sisa.domain.exception.ConflictException;

public class ServiceTypeInUseException extends ConflictException {

    public ServiceTypeInUseException(String code) {
        super("O tipo de atendimento " + code + " já tem fichas e não pode ser removido");
    }
}
