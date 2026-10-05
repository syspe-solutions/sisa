package br.com.sisa.domain.reception;

public class TicketLimitReachedException extends RuntimeException {

    public TicketLimitReachedException() {
        super("Limite diário de fichas atingido");
    }
}
