package br.com.sisa.domain.account;

import br.com.sisa.domain.exception.ConflictException;

/** An administrator tried to cut off their own access (deactivate themselves or drop their admin role). */
public class SelfLockoutException extends ConflictException {

    public SelfLockoutException(String message) {
        super(message);
    }
}
