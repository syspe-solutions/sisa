package br.com.sisa.domain.account;

import br.com.sisa.domain.exception.ResourceNotFoundException;

public class RoleNotFoundException extends ResourceNotFoundException {

    public RoleNotFoundException(String reference) {
        super("Role not found: " + reference);
    }
}
