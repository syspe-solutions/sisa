package br.com.sisa.infrastructure.security;

import java.io.Serial;
import java.util.Collection;

import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import br.com.sisa.domain.account.AuthenticatedUser;

/**
 * Spring Security's view of a signed-in user. It is what ends up in the HTTP session, so the
 * password hash is erased as soon as authentication succeeds (see {@link #eraseCredentials()}).
 */
public class SessionUser implements UserDetails, CredentialsContainer {

    @Serial
    private static final long serialVersionUID = 1L;

    private final AuthenticatedUser user;
    private String passwordHash;

    public SessionUser(AuthenticatedUser user, String passwordHash) {
        this.user = user;
        this.passwordHash = passwordHash;
    }

    public AuthenticatedUser getUser() {
        return user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return user.getRoles().stream().map(SimpleGrantedAuthority::new).toList();
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }

    /** A deactivated account is refused at sign-in and cut off on its next request. */
    @Override
    public boolean isEnabled() {
        return user.isActive();
    }

    @Override
    public void eraseCredentials() {
        this.passwordHash = null;
    }
}
