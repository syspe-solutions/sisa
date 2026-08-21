package br.com.sisa.infrastructure.security;

import java.util.Collection;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import br.com.sisa.domain.account.AuthenticatedUser;

/**
 * Authentication whose principal is our own {@link AuthenticatedUser} (local
 * id + RBAC roles) instead of the raw {@link Jwt}, so controllers can
 * {@code @AuthenticationPrincipal AuthenticatedUser} directly.
 */
public class Auth0AuthenticationToken extends AbstractAuthenticationToken {

    private final Jwt jwt;
    private final AuthenticatedUser principal;

    public Auth0AuthenticationToken(
            Jwt jwt, AuthenticatedUser principal, Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.jwt = jwt;
        this.principal = principal;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return jwt;
    }

    @Override
    public Object getPrincipal() {
        return principal;
    }
}
