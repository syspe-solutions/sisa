package br.com.sisa.domain.reception;

import br.com.sisa.domain.exception.ResourceNotFoundException;

public class NoWaitingVisitException extends ResourceNotFoundException {

    public NoWaitingVisitException(String serviceTypeCode) {
        super("No visit waiting to be called for service type: " + serviceTypeCode);
    }
}
