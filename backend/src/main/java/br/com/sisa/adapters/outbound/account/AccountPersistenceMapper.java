package br.com.sisa.adapters.outbound.account;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import br.com.sisa.domain.account.Role;

final class AccountPersistenceMapper {

    private AccountPersistenceMapper() {
    }

    static Role toDomain(RoleJpaEntity role) {
        String name = Stream.of(
                        role.getSector() == null ? null : role.getSector().getName(),
                        role.getHierarchy() == null ? null : role.getHierarchy().getName())
                .filter(Objects::nonNull)
                .reduce((sector, hierarchy) -> sector + " · " + hierarchy)
                .orElse("Sem nome");
        return new Role(role.getId(), name, authoritiesOf(role));
    }

    static List<String> authoritiesOf(RoleJpaEntity role) {
        return Stream.of(
                        role.getSector() == null ? null : role.getSector().getSlug(),
                        role.getHierarchy() == null ? null : role.getHierarchy().getSlug())
                .filter(Objects::nonNull)
                .toList();
    }
}
