package br.com.sisa.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.application.ports.out.PasswordHasher;
import br.com.sisa.application.ports.out.RoleRepository;
import br.com.sisa.application.ports.out.UserAccountRepository;
import br.com.sisa.domain.account.AccountCredentials;
import br.com.sisa.domain.account.AuthenticatedUser;
import br.com.sisa.domain.account.Role;
import br.com.sisa.domain.account.UserAccount;
import br.com.sisa.domain.account.WeakPasswordException;

class AdminBootstrapServiceTest {

    private final Role nursing = new Role(UUID.randomUUID(), "Enfermagem", List.of("enfermagem"));
    private final Role admin = new Role(UUID.randomUUID(), "Administrador", List.of("admin"));

    private final UserAccountRepository userRepository = mock(UserAccountRepository.class);
    private final AccountRepository accountRepository = mock(AccountRepository.class);
    private final RoleRepository roleRepository = mock(RoleRepository.class);
    private final PasswordHasher passwordHasher = mock(PasswordHasher.class);
    private final AdminBootstrapService service =
            new AdminBootstrapService(userRepository, accountRepository, roleRepository, passwordHasher);

    AdminBootstrapServiceTest() {
        when(roleRepository.findAll()).thenReturn(List.of(nursing, admin));
        when(passwordHasher.hash(any())).thenAnswer(call -> "hash:" + call.getArgument(0));
    }

    private void accountWithPassword(String email, String hash) {
        AuthenticatedUser user = AuthenticatedUser.of(UUID.randomUUID(), email, "X", null, true, false, List.of());
        when(accountRepository.findCredentialsByEmail(email)).thenReturn(Optional.of(new AccountCredentials(user, hash)));
    }

    @Test
    void shouldCreateTheAdminWithATemporaryPasswordOnAFreshInstall() {
        when(userRepository.findByEmail("chefe@clinica.com")).thenReturn(Optional.empty());
        when(accountRepository.findCredentialsByEmail("chefe@clinica.com")).thenReturn(Optional.empty());

        service.ensureAdmin(" Chefe@Clinica.com ", "Chefe", "provisoria1");

        ArgumentCaptor<UserAccount> saved = ArgumentCaptor.forClass(UserAccount.class);
        verify(userRepository).saveWithTemporaryPassword(saved.capture(), eq("hash:provisoria1"));
        assertThat(saved.getValue().email()).isEqualTo("chefe@clinica.com");
        assertThat(saved.getValue().isAdmin()).isTrue();
        assertThat(saved.getValue().active()).isTrue();
    }

    @Test
    void shouldPromoteAndReactivateAnExistingAccountAndGiveItAPasswordWhenItHasNone() {
        UserAccount existing = UserAccount.register("Ana", "ana@clinica.com", null, null, List.of(nursing)).withActive(false);
        when(userRepository.findByEmail("ana@clinica.com")).thenReturn(Optional.of(existing));
        accountWithPassword("ana@clinica.com", null);

        service.ensureAdmin("ana@clinica.com", "Ana", "provisoria1");

        ArgumentCaptor<UserAccount> saved = ArgumentCaptor.forClass(UserAccount.class);
        verify(userRepository).saveWithTemporaryPassword(saved.capture(), eq("hash:provisoria1"));
        assertThat(saved.getValue().id()).isEqualTo(existing.id());
        assertThat(saved.getValue().roles()).containsExactlyInAnyOrder(nursing, admin);
        assertThat(saved.getValue().active()).isTrue();
    }

    @Test
    void shouldNeverOverwriteAPasswordSomeoneAlreadyChose() {
        UserAccount existing = UserAccount.register("Ana", "ana@clinica.com", null, null, List.of(admin));
        when(userRepository.findByEmail("ana@clinica.com")).thenReturn(Optional.of(existing));
        accountWithPassword("ana@clinica.com", "hash:a-minha-senha");

        service.ensureAdmin("ana@clinica.com", "Ana", "provisoria1");

        verify(userRepository, never()).saveWithTemporaryPassword(any(), any());
        verify(userRepository).save(any());
        verify(accountRepository, never()).updatePassword(any(), any(), org.mockito.ArgumentMatchers.anyBoolean());
    }

    @Test
    void shouldRefuseAWeakBootstrapPassword() {
        assertThrows(WeakPasswordException.class, () -> service.ensureAdmin("chefe@clinica.com", "Chefe", "123"));
        verify(userRepository, never()).saveWithTemporaryPassword(any(), any());
    }
}
