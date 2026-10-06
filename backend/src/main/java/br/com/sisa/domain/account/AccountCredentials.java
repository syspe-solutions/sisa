package br.com.sisa.domain.account;

/** A user together with their password hash; the hash is null until a password has been set. */
public record AccountCredentials(AuthenticatedUser user, String passwordHash) {
}
