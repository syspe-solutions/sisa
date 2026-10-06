package br.com.sisa.application.usecases.account;

public interface BootstrapAdminUseCase {

    /**
     * Makes sure an active administrator with this email exists and can sign in: creates the
     * account if needed, grants the admin role and sets the given password only when the
     * account has none yet (it never overwrites a password someone already chose).
     */
    void ensureAdmin(String email, String name, String temporaryPassword);
}
