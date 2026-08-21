package br.com.sisa.adapters.outbound.account;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.domain.account.AuthenticatedUser;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class AccountPersistenceAdapter implements AccountRepository {

    private final UserJpaRepository userJpaRepository;
    private final UserRoleJpaRepository userRoleJpaRepository;

    @Override
    @Transactional
    public AuthenticatedUser findOrCreateByEmail(String email, String name) {
        UserJpaEntity user = userJpaRepository
                .findByEmailIgnoreCase(email)
                .orElseGet(() -> userJpaRepository.save(
                        new UserJpaEntity(UUID.randomUUID(), null, null, name, email)));

        return AuthenticatedUser.of(user.getId(), user.getEmail(), user.getName(), rolesOf(user.getId()));
    }

    private List<String> rolesOf(UUID userId) {
        List<String> slugs = new ArrayList<>();
        for (UserRoleJpaEntity userRole : userRoleJpaRepository.findById_UserId(userId)) {
            RoleJpaEntity role = userRole.getRole();
            if (role.getHierarchy() != null) slugs.add(role.getHierarchy().getSlug());
            if (role.getSector() != null) slugs.add(role.getSector().getSlug());
        }
        return slugs.stream().filter(Objects::nonNull).toList();
    }
}
