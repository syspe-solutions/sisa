package br.com.sisa.domain.reception;

public class DuplicateCallCodeException extends RuntimeException {

    public DuplicateCallCodeException(String callCode) {
        super("Código já utilizado hoje: " + callCode);
    }
}
