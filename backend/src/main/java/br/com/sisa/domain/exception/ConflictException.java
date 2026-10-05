package br.com.sisa.domain.exception;

/** A request that is well-formed but clashes with the current state (duplicates, protected resources). */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
