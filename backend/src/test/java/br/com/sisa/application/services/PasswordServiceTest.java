package br.com.sisa.application.services;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.application.ports.out.PasswordHasher;
import br.com.sisa.domain.account.AccountCredentials;
import br.com.sisa.domain.account.AuthenticatedUser;
import br.com.sisa.domain.account.UserNotFoundException;
import br.com.sisa.domain.account.WeakPasswordException;
import br.com.sisa.domain.account.WrongPasswordException;

class PasswordServiceTest {

    private final AccountRepository accountRepository = mock(AccountRepository.class);
    private final PasswordHasher passwordHasher = mock(PasswordHasher.class);
    private final PasswordService service = new PasswordService(accountRepository, passwordHasher);

    private final UUID userId = UUID.randomUUID();

    PasswordServiceTest() {
        when(passwordHasher.hash(any())).thenAnswer(call -> "hash:" + call.getArgument(0));
        when(passwordHasher.matches(any(), any())).thenAnswer(call -> ("hash:" + call.getArgument(0)).equals(call.getArgument(1)));
    }

    private void storedPassword(String hash) {
        AuthenticatedUser user = AuthenticatedUser.of(userId, "ana@clinica.com", "Ana", null, true, true, List.of());
        when(accountRepository.findCredentialsById(userId)).thenReturn(Optional.of(new AccountCredentials(user, hash)));
    }

    @Test
    void shouldChangeThePasswordAndClearTheMustChangeFlag() {
        storedPassword("hash:provisoria1");

        service.change(userId, "provisoria1", "senha-definitiva");

        verify(accountRepository).updatePassword(userId, "hash:senha-definitiva", false);
    }

    @Test
    void shouldRefuseAWrongCurrentPassword() {
        storedPassword("hash:provisoria1");

        assertThrows(WrongPasswordException.class, () -> service.change(userId, "errada-errada", "senha-definitiva"));
        verify(accountRepository, never()).updatePassword(any(), any(), anyBoolean());
    }

    @Test
    void shouldRefuseWhenTheAccountHasNoPasswordYet() {
        storedPassword(null);

        assertThrows(WrongPasswordException.class, () -> service.change(userId, "qualquer-uma", "senha-definitiva"));
    }

    @Test
    void shouldRefuseAWeakNewPassword() {
        storedPassword("hash:provisoria1");

        assertThrows(WeakPasswordException.class, () -> service.change(userId, "provisoria1", "curta"));
        verify(accountRepository, never()).updatePassword(any(), any(), anyBoolean());
    }

    @Test
    void shouldRefuseReusingTheCurrentPassword() {
        storedPassword("hash:provisoria1");

        assertThrows(WrongPasswordException.class, () -> service.change(userId, "provisoria1", "provisoria1"));
    }

    @Test
    void shouldFailForAnUnknownUser() {
        when(accountRepository.findCredentialsById(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> service.change(userId, "a", "b"));
    }
}
