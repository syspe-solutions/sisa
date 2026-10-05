package br.com.sisa.domain.account;

import br.com.sisa.domain.exception.ConflictException;

public class DuplicateUserException extends ConflictException {

    public DuplicateUserException(String message) {
        super(message);
    }
}
