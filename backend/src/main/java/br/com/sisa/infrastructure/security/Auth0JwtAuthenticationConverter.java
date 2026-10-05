package br.com.sisa.infrastructure.security;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.domain.account.AuthenticatedUser;
import br.com.sisa.domain.account.Role;

/**
 * Turns a validated Auth0 token into an {@link Auth0AuthenticationToken},
 * resolving/provisioning the local user by email and loading their roles.
 *
 * The SPA sends its Auth0 ID token as the bearer, not the access token: with
 * no custom Auth0 API/audience registered, Auth0's access token for this app
 * is opaque and carries no email/name claims, while the ID token is always a
 * verifiable JWT with standard OIDC claims. {@code aud} on it is therefore
 * the SPA's own client id (see application.yml's audiences setting), not a
 * dedicated API identifier — fine for this single-client setup, but revisit
 * if a second client needs to call this API.
 */
@Component
class Auth0JwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final AccountRepository accountRepository;
    private final Set<String> bootstrapAdminEmails;

    /**
     * @param bootstrapAdminEmails emails granted the admin role on sign-in, so the very first
     *     administrator (who can then manage everyone else) does not need a manual database edit
     */
    Auth0JwtAuthenticationConverter(
            AccountRepository accountRepository,
            @Value("${sisa.security.bootstrap-admin-emails:}") List<String> bootstrapAdminEmails) {
        this.accountRepository = accountRepository;
        this.bootstrapAdminEmails = bootstrapAdminEmails.stream()
                .map(email -> email.trim().toLowerCase())
                .filter(email -> !email.isEmpty())
                .collect(Collectors.toSet());
    }

    @Override
    public Auth0AuthenticationToken convert(Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        String name = jwt.getClaimAsString("name");

        AuthenticatedUser user = accountRepository.findOrCreateByEmail(email, name);

        boolean bootstrapAdmin = email != null && bootstrapAdminEmails.contains(email.toLowerCase());
        if (bootstrapAdmin && !user.getRoles().contains(Role.ADMIN_AUTHORITY)) {
            user = accountRepository.promoteToAdmin(user.getId());
        }
        if (!user.isActive()) {
            throw new DisabledException("User account is deactivated");
        }

        List<GrantedAuthority> authorities =
                user.getRoles().stream().map(SimpleGrantedAuthority::new).collect(Collectors.toList());

        return new Auth0AuthenticationToken(jwt, user, authorities);
    }
}
