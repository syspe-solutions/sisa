package br.com.sisa.triagem.adapter.out.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface TriagemJpaRepository extends JpaRepository<TriagemJpaEntity, UUID> {
}
