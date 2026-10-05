package br.com.sisa.domain.patient;

public class InvalidCpfException extends RuntimeException {

    public InvalidCpfException(String cpf) {
        super("CPF inválido: " + cpf);
    }
}
