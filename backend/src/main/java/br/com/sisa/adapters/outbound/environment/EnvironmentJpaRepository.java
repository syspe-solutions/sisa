package br.com.sisa.adapters.outbound.environment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface EnvironmentJpaRepository extends JpaRepository<EnvironmentJpaEntity, UUID> {

    Optional<EnvironmentJpaEntity> findByNameIgnoreCase(String name);

    List<EnvironmentJpaEntity> findAllByOrderByNameAsc();
}
