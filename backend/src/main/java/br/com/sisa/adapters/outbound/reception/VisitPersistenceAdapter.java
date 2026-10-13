package br.com.sisa.adapters.outbound.reception;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import br.com.sisa.application.ports.out.VisitRepository;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.reception.VisitStatus;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class VisitPersistenceAdapter implements VisitRepository {

    private final VisitJpaRepository visitJpaRepository;

    @Override
    public Visit save(Visit visit) {
        VisitJpaEntity entity = VisitPersistenceMapper.toEntity(visit);
        VisitJpaEntity saved = visitJpaRepository.save(entity);
        return VisitPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<Visit> findById(UUID id) {
        return visitJpaRepository.findById(id).map(VisitPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Visit> findByCallCodeAndDate(String callCode, LocalDate date) {
        return visitJpaRepository
                .findByCallCodeAndArrivedAtBetween(callCode, date.atStartOfDay(), date.plusDays(1).atStartOfDay())
                .map(VisitPersistenceMapper::toDomain);
    }

    @Override
    public List<String> findCallCodesByDate(LocalDate date) {
        return visitJpaRepository.findCallCodesBetween(date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }

    @Override
    public List<Visit> findAll() {
        return visitJpaRepository.findAll().stream()
                .map(VisitPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<Visit> findByPatientId(UUID patientId) {
        return visitJpaRepository.findByPatientIdOrderByArrivedAtDesc(patientId).stream()
                .map(VisitPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<Visit> findMostRecent(int limit) {
        return visitJpaRepository.findAllByOrderByArrivedAtDesc(PageRequest.of(0, limit)).stream()
                .map(VisitPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<Visit> findWaitingByServiceType(UUID serviceTypeId) {
        return visitJpaRepository
                .findByServiceTypeIdAndStatusOrderByArrivedAtAsc(serviceTypeId, VisitStatus.WAITING).stream()
                .map(VisitPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<Visit> findIssuedByServiceType(UUID serviceTypeId) {
        return visitJpaRepository
                .findByServiceTypeIdAndStatusOrderByArrivedAtAsc(serviceTypeId, VisitStatus.ISSUED).stream()
                .map(VisitPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<Visit> findMostRecentCalledPatient(UUID serviceTypeId, int limit) {
        return visitJpaRepository
                .findByServiceTypeIdAndStatusAndPatientIdIsNotNullOrderByCalledAtDesc(
                        serviceTypeId, VisitStatus.CALLED, PageRequest.of(0, limit))
                .stream()
                .map(VisitPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<Visit> findMostRecentCalledEntrant(UUID serviceTypeId, int limit) {
        return visitJpaRepository
                .findByServiceTypeIdAndStatusAndPatientIdIsNullOrderByCalledAtDesc(
                        serviceTypeId, VisitStatus.CALLED, PageRequest.of(0, limit))
                .stream()
                .map(VisitPersistenceMapper::toDomain)
                .toList();
    }
}
