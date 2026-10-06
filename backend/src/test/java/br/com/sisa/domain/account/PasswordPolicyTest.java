package br.com.sisa.domain.account;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PasswordPolicyTest {

    @Test
    void shouldAcceptPasswordsWithinTheLimits() {
        assertDoesNotThrow(() -> PasswordPolicy.validate("12345678"));
        assertDoesNotThrow(() -> PasswordPolicy.validate("a".repeat(72)));
    }

    @Test
    void shouldRejectTooShortOrTooLongPasswords() {
        assertThrows(WeakPasswordException.class, () -> PasswordPolicy.validate("1234567"));
        assertThrows(WeakPasswordException.class, () -> PasswordPolicy.validate("a".repeat(73)));
    }

    @Test
    void shouldRejectMissingAndBlankPasswords() {
        assertThrows(WeakPasswordException.class, () -> PasswordPolicy.validate(null));
        assertThrows(WeakPasswordException.class, () -> PasswordPolicy.validate("        "));
    }
}
