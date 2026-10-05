package br.com.sisa.adapters.outbound.account;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.domain.account.AuthenticatedUser;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class AccountPersistenceAdapter implements AccountRepository {

    private static final String ADMIN_HIERARCHY_SLUG = "admin";

    private final UserJpaRepository userJpaRepository;
    private final UserRoleJpaRepository userRoleJpaRepository;
    private final RoleJpaRepository roleJpaRepository;

    @Override
    @Transactional
    public AuthenticatedUser findOrCreateByEmail(String email, String name) {
        UserJpaEntity user = userJpaRepository
                .findByEmailIgnoreCase(email)
                .orElseGet(() -> userJpaRepository.save(
                        new UserJpaEntity(UUID.randomUUID(), null, name, email, null, true)));

        return toAuthenticatedUser(user);
    }

    @Override
    @Transactional
    public AuthenticatedUser promoteToAdmin(UUID userId) {
        UserJpaEntity user = userJpaRepository.findById(userId).orElseThrow();
        RoleJpaEntity adminRole = roleJpaRepository.findFirstByHierarchy_Slug(ADMIN_HIERARCHY_SLUG)
                .orElseThrow(() -> new IllegalStateException("Admin role missing from the RBAC catalog"));

        boolean alreadyAdmin = userRoleJpaRepository.findById_UserId(userId).stream()
                .anyMatch(userRole -> userRole.getRole().getId().equals(adminRole.getId()));
        if (!alreadyAdmin) {
            userRoleJpaRepository.save(
                    new UserRoleJpaEntity(new UserRoleId(userId, adminRole.getId()), adminRole, user));
        }
        return toAuthenticatedUser(user);
    }

    private AuthenticatedUser toAuthenticatedUser(UserJpaEntity user) {
        return AuthenticatedUser.of(
                user.getId(), user.getEmail(), user.getName(), user.getLicenseNumber(), user.isActive(),
                authoritiesOf(user.getId()));
    }

    private List<String> authoritiesOf(UUID userId) {
        return userRoleJpaRepository.findById_UserId(userId).stream()
                .flatMap(userRole -> AccountPersistenceMapper.authoritiesOf(userRole.getRole()).stream())
                .distinct()
                .toList();
    }
}
