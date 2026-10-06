package br.com.sisa.infrastructure.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import br.com.sisa.application.ports.out.AccountRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
class LocalUserDetailsService implements UserDetailsService {

    private final AccountRepository accountRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return accountRepository.findCredentialsByEmail(email.trim())
                // A pre-registered account whose password was never set cannot sign in.
                .filter(credentials -> credentials.passwordHash() != null)
                .map(credentials -> new SessionUser(credentials.user(), credentials.passwordHash()))
                .orElseThrow(() -> new UsernameNotFoundException("No sign-in available for " + email));
    }
}
