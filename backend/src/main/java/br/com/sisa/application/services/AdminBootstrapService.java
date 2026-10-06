package br.com.sisa.application.services;

import org.springframework.stereotype.Service;

import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.application.ports.out.PasswordHasher;
import br.com.sisa.application.ports.out.RoleRepository;
import br.com.sisa.application.ports.out.UserAccountRepository;
import br.com.sisa.application.usecases.account.BootstrapAdminUseCase;
import br.com.sisa.domain.account.PasswordPolicy;
import br.com.sisa.domain.account.Role;
import br.com.sisa.domain.account.UserAccount;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminBootstrapService implements BootstrapAdminUseCase {

    private final UserAccountRepository userAccountRepository;
    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final PasswordHasher passwordHasher;

    @Override
    public void ensureAdmin(String email, String name, String temporaryPassword) {
        PasswordPolicy.validate(temporaryPassword);
        String normalizedEmail = email.trim().toLowerCase();
        Role adminRole = roleRepository.findAll().stream()
                .filter(Role::grantsAdmin)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Admin role missing from the RBAC catalog"));

        UserAccount user = userAccountRepository.findByEmail(normalizedEmail)
                .map(existing -> existing.withRole(adminRole).withActive(true))
                .orElseGet(() -> UserAccount.register(name, normalizedEmail, null, null, java.util.List.of(adminRole)));

        boolean hasPassword = accountRepository.findCredentialsByEmail(normalizedEmail)
                .map(credentials -> credentials.passwordHash() != null)
                .orElse(false);

        if (hasPassword) {
            userAccountRepository.save(user);
        } else {
            userAccountRepository.saveWithTemporaryPassword(user, passwordHasher.hash(temporaryPassword));
        }
    }
}
