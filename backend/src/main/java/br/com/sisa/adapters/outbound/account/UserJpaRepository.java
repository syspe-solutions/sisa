package br.com.sisa.adapters.outbound.account;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface UserJpaRepository extends JpaRepository<UserJpaEntity, UUID> {

    Optional<UserJpaEntity> findByEmailIgnoreCase(String email);

    Optional<UserJpaEntity> findByCpf(String cpf);

    @Query("""
            select u from UserJpaEntity u
            where lower(u.name) like :q or lower(u.email) like :q
            order by lower(u.name)
            """)
    Page<UserJpaEntity> search(@Param("q") String q, Pageable pageable);

    @Query("""
            select u from UserJpaEntity u
            where u.active = :active and (lower(u.name) like :q or lower(u.email) like :q)
            order by lower(u.name)
            """)
    Page<UserJpaEntity> searchByActive(@Param("q") String q, @Param("active") boolean active, Pageable pageable);
}
