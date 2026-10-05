package br.com.sisa.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.oauth2.jwt.Jwt;

import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.domain.account.AuthenticatedUser;

class Auth0JwtAuthenticationConverterTest {

    private final AccountRepository accountRepository = mock(AccountRepository.class);
    private final UUID userId = UUID.randomUUID();

    private Jwt jwt(String email) {
        return Jwt.withTokenValue("token").header("alg", "none").claim("email", email).claim("name", "Fulano").build();
    }

    private AuthenticatedUser user(boolean active, String... authorities) {
        return AuthenticatedUser.of(userId, "fulano@clinica.com", "Fulano", null, active, List.of(authorities));
    }

    private Auth0JwtAuthenticationConverter converter(String... bootstrapEmails) {
        return new Auth0JwtAuthenticationConverter(accountRepository, List.of(bootstrapEmails));
    }

    @Test
    void shouldExposeSectorAndHierarchySlugsAsAuthorities() {
        when(accountRepository.findOrCreateByEmail("fulano@clinica.com", "Fulano"))
                .thenReturn(user(true, "enfermagem"));

        Auth0AuthenticationToken token = converter().convert(jwt("fulano@clinica.com"));

        assertThat(token.getAuthorities()).extracting(Object::toString).containsExactly("enfermagem");
    }

    @Test
    void shouldGrantAdminToABootstrapEmailIgnoringCase() {
        when(accountRepository.findOrCreateByEmail("Fulano@Clinica.com", "Fulano")).thenReturn(user(true));
        when(accountRepository.promoteToAdmin(userId)).thenReturn(user(true, "admin"));

        Auth0AuthenticationToken token = converter(" fulano@clinica.com ").convert(jwt("Fulano@Clinica.com"));

        assertThat(token.getAuthorities()).extracting(Object::toString).containsExactly("admin");
    }

    @Test
    void shouldNotPromoteAnExistingAdminAgain() {
        when(accountRepository.findOrCreateByEmail("fulano@clinica.com", "Fulano"))
                .thenReturn(user(true, "admin"));

        converter("fulano@clinica.com").convert(jwt("fulano@clinica.com"));

        verify(accountRepository, never()).promoteToAdmin(userId);
    }

    @Test
    void shouldNotPromoteEmailsOutsideTheBootstrapList() {
        when(accountRepository.findOrCreateByEmail("fulano@clinica.com", "Fulano")).thenReturn(user(true));

        converter("chefe@clinica.com").convert(jwt("fulano@clinica.com"));

        verify(accountRepository, never()).promoteToAdmin(userId);
    }

    @Test
    void shouldRejectADeactivatedUser() {
        when(accountRepository.findOrCreateByEmail("fulano@clinica.com", "Fulano")).thenReturn(user(false, "admin"));

        assertThrows(DisabledException.class, () -> converter().convert(jwt("fulano@clinica.com")));
    }
}
