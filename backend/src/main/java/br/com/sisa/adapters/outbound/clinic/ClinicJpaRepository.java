package br.com.sisa.adapters.outbound.clinic;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface ClinicJpaRepository extends JpaRepository<ClinicJpaEntity, UUID> {
}
