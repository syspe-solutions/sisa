package br.com.sisa.adapters.outbound.account;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;

import br.com.sisa.application.ports.out.RoleRepository;
import br.com.sisa.domain.account.Role;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class RolePersistenceAdapter implements RoleRepository {

    private final RoleJpaRepository roleJpaRepository;

    @Override
    public List<Role> findAll() {
        return roleJpaRepository.findAll().stream()
                .map(AccountPersistenceMapper::toDomain)
                .sorted(Comparator.comparing(Role::name))
                .toList();
    }

    @Override
    public List<Role> findAllById(Collection<UUID> ids) {
        return roleJpaRepository.findAllById(ids).stream().map(AccountPersistenceMapper::toDomain).toList();
    }
}
