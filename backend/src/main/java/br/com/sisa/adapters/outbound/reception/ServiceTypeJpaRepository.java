package br.com.sisa.adapters.outbound.reception;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface ServiceTypeJpaRepository extends JpaRepository<ServiceTypeJpaEntity, UUID> {

    Optional<ServiceTypeJpaEntity> findByCode(String code);
}
