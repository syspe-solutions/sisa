package br.com.sisa.domain.reception;

import br.com.sisa.domain.exception.ResourceNotFoundException;

public class NoPreviousCallException extends ResourceNotFoundException {

    public NoPreviousCallException(String serviceTypeCode) {
        super("No previous call for service type: " + serviceTypeCode);
    }
}
