package br.com.sisa.testsupport;

import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.domain.account.AuthenticatedUser;
import br.com.sisa.infrastructure.security.SessionUser;

/**
 * Signs a request in as a given user. The security filter re-reads the user from the
 * {@link AccountRepository} on every request, so the (mocked) repository is stubbed to agree.
 */
public final class Sessions {

    private Sessions() {
    }

    public static RequestPostProcessor signedInAs(AccountRepository accountRepository, String... authorities) {
        return signedInAs(accountRepository, UUID.randomUUID(), authorities);
    }

    public static RequestPostProcessor signedInAs(AccountRepository accountRepository, UUID id, String... authorities) {
        AuthenticatedUser user = AuthenticatedUser.of(
                id, "usuario@clinica.com", "Usuário", null, true, false, List.of(authorities));
        given(accountRepository.findAuthenticatedById(id)).willReturn(Optional.of(user));
        SessionUser principal = new SessionUser(user, null);
        return authentication(
                UsernamePasswordAuthenticationToken.authenticated(principal, null, principal.getAuthorities()));
    }
}
