package br.com.sisa.domain.clinic;

public class InvalidCnesException extends RuntimeException {

    public InvalidCnesException(String cnes) {
        super("CNES inválido: " + cnes);
    }
}
