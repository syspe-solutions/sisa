package br.com.sisa.domain.account;

/** Rules every new password must follow. 72 is bcrypt's input limit (longer input is silently cut). */
public final class PasswordPolicy {

    public static final int MIN_LENGTH = 8;
    public static final int MAX_LENGTH = 72;

    private PasswordPolicy() {
    }

    public static void validate(String password) {
        if (password == null || password.length() < MIN_LENGTH || password.length() > MAX_LENGTH) {
            throw new WeakPasswordException(
                    "A senha deve ter entre " + MIN_LENGTH + " e " + MAX_LENGTH + " caracteres");
        }
        if (password.isBlank()) {
            throw new WeakPasswordException("A senha não pode ser só espaços");
        }
    }
}
