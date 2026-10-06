package br.com.sisa.adapters.outbound.account;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.sisa.application.common.PageResult;
import br.com.sisa.application.ports.out.UserAccountRepository;
import br.com.sisa.domain.account.Role;
import br.com.sisa.domain.account.UserAccount;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class UserAccountPersistenceAdapter implements UserAccountRepository {

    private final UserJpaRepository userJpaRepository;
    private final UserRoleJpaRepository userRoleJpaRepository;
    private final RoleJpaRepository roleJpaRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResult<UserAccount> search(String query, Boolean active, int page, int size) {
        String like = "%" + query.toLowerCase() + "%";
        PageRequest pageRequest = PageRequest.of(page, size);
        Page<UserJpaEntity> result = active == null
                ? userJpaRepository.search(like, pageRequest)
                : userJpaRepository.searchByActive(like, active, pageRequest);

        Map<UUID, List<Role>> rolesByUser = rolesOf(result.getContent().stream().map(UserJpaEntity::getId).toList());
        List<UserAccount> users = result.getContent().stream()
                .map(user -> toDomain(user, rolesByUser.getOrDefault(user.getId(), List.of())))
                .toList();
        return new PageResult<>(users, page, size, result.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserAccount> findById(UUID id) {
        return userJpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserAccount> findByEmail(String email) {
        return userJpaRepository.findByEmailIgnoreCase(email).map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserAccount> findByCpf(String cpf) {
        return userJpaRepository.findByCpf(cpf).map(this::toDomain);
    }

    @Override
    @Transactional
    public UserAccount save(UserAccount user) {
        return persist(user, null);
    }

    @Override
    @Transactional
    public UserAccount saveWithTemporaryPassword(UserAccount user, String passwordHash) {
        return persist(user, passwordHash);
    }

    /** Updates the existing row in place so columns this model does not carry (the password) survive. */
    private UserAccount persist(UserAccount user, String newPasswordHash) {
        UserJpaEntity entity = userJpaRepository.findById(user.id()).orElseGet(() -> {
            UserJpaEntity created = new UserJpaEntity();
            created.setIdOnce(user.id());
            return created;
        });
        entity.setName(user.name());
        entity.setEmail(user.email());
        entity.setCpf(user.cpf());
        entity.setLicenseNumber(user.licenseNumber());
        entity.setActive(user.active());
        if (newPasswordHash != null) {
            entity.setPasswordHash(newPasswordHash);
            entity.setMustChangePassword(true);
        }
        UserJpaEntity saved = userJpaRepository.save(entity);
        replaceRoles(saved, user.roles());
        return toDomain(saved);
    }

    private void replaceRoles(UserJpaEntity user, List<Role> roles) {
        Set<UUID> wanted = roles.stream().map(Role::id).collect(Collectors.toSet());
        List<UserRoleJpaEntity> current = userRoleJpaRepository.findById_UserId(user.getId());

        userRoleJpaRepository.deleteAll(
                current.stream().filter(userRole -> !wanted.contains(userRole.getRole().getId())).toList());

        Set<UUID> kept = current.stream().map(userRole -> userRole.getRole().getId()).collect(Collectors.toSet());
        for (RoleJpaEntity role : roleJpaRepository.findAllById(wanted)) {
            if (!kept.contains(role.getId())) {
                userRoleJpaRepository.save(
                        new UserRoleJpaEntity(new UserRoleId(user.getId(), role.getId()), role, user));
            }
        }
    }

    private Map<UUID, List<Role>> rolesOf(Collection<UUID> userIds) {
        return userRoleJpaRepository.findById_UserIdIn(userIds).stream()
                .collect(Collectors.groupingBy(
                        userRole -> userRole.getId().getUserId(),
                        Collectors.mapping(
                                userRole -> AccountPersistenceMapper.toDomain(userRole.getRole()),
                                Collectors.toList())));
    }

    private UserAccount toDomain(UserJpaEntity user) {
        return toDomain(user, rolesOf(List.of(user.getId())).getOrDefault(user.getId(), List.of()));
    }

    private UserAccount toDomain(UserJpaEntity user, List<Role> roles) {
        return new UserAccount(
                user.getId(), user.getName(), user.getEmail(), user.getCpf(), user.getLicenseNumber(),
                user.isActive(), user.isMustChangePassword(), roles);
    }
}
