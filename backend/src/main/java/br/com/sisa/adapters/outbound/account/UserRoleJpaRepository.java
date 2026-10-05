package br.com.sisa.adapters.outbound.account;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface UserRoleJpaRepository extends JpaRepository<UserRoleJpaEntity, UserRoleId> {

    List<UserRoleJpaEntity> findById_UserId(UUID userId);

    List<UserRoleJpaEntity> findById_UserIdIn(Collection<UUID> userIds);
}
