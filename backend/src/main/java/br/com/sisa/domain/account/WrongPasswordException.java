package br.com.sisa.domain.account;

/** The current password given when changing it does not match, or the new one is not acceptable. */
public class WrongPasswordException extends RuntimeException {

    public WrongPasswordException(String message) {
        super(message);
    }
}
