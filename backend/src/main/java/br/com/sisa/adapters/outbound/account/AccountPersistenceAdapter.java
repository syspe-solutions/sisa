package br.com.sisa.adapters.outbound.account;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.domain.account.AccountCredentials;
import br.com.sisa.domain.account.AuthenticatedUser;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class AccountPersistenceAdapter implements AccountRepository {

    private final UserJpaRepository userJpaRepository;
    private final UserRoleJpaRepository userRoleJpaRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<AccountCredentials> findCredentialsByEmail(String email) {
        return userJpaRepository.findByEmailIgnoreCase(email).map(this::toCredentials);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AccountCredentials> findCredentialsById(UUID id) {
        return userJpaRepository.findById(id).map(this::toCredentials);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AuthenticatedUser> findAuthenticatedById(UUID id) {
        return userJpaRepository.findById(id).map(this::toAuthenticatedUser);
    }

    @Override
    @Transactional
    public void updatePassword(UUID userId, String passwordHash, boolean mustChangePassword) {
        UserJpaEntity user = userJpaRepository.findById(userId).orElseThrow();
        user.setPasswordHash(passwordHash);
        user.setMustChangePassword(mustChangePassword);
    }

    private AccountCredentials toCredentials(UserJpaEntity user) {
        return new AccountCredentials(toAuthenticatedUser(user), user.getPasswordHash());
    }

    private AuthenticatedUser toAuthenticatedUser(UserJpaEntity user) {
        return AuthenticatedUser.of(
                user.getId(), user.getEmail(), user.getName(), user.getLicenseNumber(), user.isActive(),
                user.isMustChangePassword(), authoritiesOf(user.getId()));
    }

    private List<String> authoritiesOf(UUID userId) {
        return userRoleJpaRepository.findById_UserId(userId).stream()
                .flatMap(userRole -> AccountPersistenceMapper.authoritiesOf(userRole.getRole()).stream())
                .distinct()
                .toList();
    }
}
