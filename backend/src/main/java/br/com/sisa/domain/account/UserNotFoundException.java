package br.com.sisa.domain.account;

import br.com.sisa.domain.exception.ResourceNotFoundException;

public class UserNotFoundException extends ResourceNotFoundException {

    public UserNotFoundException(String reference) {
        super("User not found: " + reference);
    }
}
