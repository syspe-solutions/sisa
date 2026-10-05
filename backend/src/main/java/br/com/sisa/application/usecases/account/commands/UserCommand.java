package br.com.sisa.application.usecases.account.commands;

import java.util.List;
import java.util.UUID;

/** Email is only used on creation: it is the login identity and cannot be changed afterwards. */
public record UserCommand(String name, String email, String cpf, String licenseNumber, List<UUID> roleIds) {
}
