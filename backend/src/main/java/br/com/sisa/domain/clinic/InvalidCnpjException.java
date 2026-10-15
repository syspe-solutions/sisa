package br.com.sisa.domain.clinic;

public class InvalidCnpjException extends RuntimeException {

    public InvalidCnpjException(String cnpj) {
        super("CNPJ inválido: " + cnpj);
    }
}
