package br.com.sisa.domain.reception;

import br.com.sisa.domain.exception.ConflictException;

public class InvalidVisitTransitionException extends ConflictException {

    public InvalidVisitTransitionException(String callCode, VisitStatus status, String action) {
        super("A ficha " + callCode + " está em " + status + " e não pode " + action);
    }
}
