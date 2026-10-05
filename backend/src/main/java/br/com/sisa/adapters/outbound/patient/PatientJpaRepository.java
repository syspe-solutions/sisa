package br.com.sisa.adapters.outbound.patient;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface PatientJpaRepository extends JpaRepository<PatientJpaEntity, UUID> {

    Optional<PatientJpaEntity> findByCpf(String cpf);

    @Query("""
            select p from PatientJpaEntity p
            where lower(p.patientName) like :nameLike
               or (:digits <> '' and replace(replace(p.cpf, '.', ''), '-', '') like :digitsLike)
            order by lower(p.patientName)
            """)
    Page<PatientJpaEntity> search(
            @Param("nameLike") String nameLike,
            @Param("digits") String digits,
            @Param("digitsLike") String digitsLike,
            Pageable pageable);
}
