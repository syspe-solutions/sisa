package br.com.sisa.application.usecases.account;

import java.util.UUID;

public interface ChangePasswordUseCase {

    /** Replaces the user's password after checking the current one; clears the "must change" flag. */
    void change(UUID userId, String currentPassword, String newPassword);
}
