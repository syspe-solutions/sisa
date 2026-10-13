package br.com.sisa.domain.reception;

import br.com.sisa.domain.exception.ResourceNotFoundException;

public class NoIssuedTicketException extends ResourceNotFoundException {

    public NoIssuedTicketException(String serviceTypeCode) {
        super("No ticket waiting to be called for service type: " + serviceTypeCode);
    }
}
