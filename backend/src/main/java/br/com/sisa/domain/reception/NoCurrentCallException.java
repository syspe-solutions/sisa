package br.com.sisa.domain.reception;

import br.com.sisa.domain.exception.ResourceNotFoundException;

public class NoCurrentCallException extends ResourceNotFoundException {

    public NoCurrentCallException(String serviceTypeCode) {
        super("No current call for service type: " + serviceTypeCode);
    }
}
