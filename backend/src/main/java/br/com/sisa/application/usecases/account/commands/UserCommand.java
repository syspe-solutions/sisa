package br.com.sisa.application.usecases.account.commands;

import java.util.List;
import java.util.UUID;

/**
 * Email and temporaryPassword are only used on creation: the email is the login identity and
 * cannot be changed afterwards, and passwords are reset through their own use case.
 */
public record UserCommand(
        String name, String email, String cpf, String licenseNumber, List<UUID> roleIds,
        String temporaryPassword) {
}
