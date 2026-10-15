package br.com.sisa.testsupport;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.sisa.application.ports.out.TriageRepository;
import br.com.sisa.domain.triage.Triage;

public class InMemoryTriageRepository implements TriageRepository {

    private final List<Triage> triages = new ArrayList<>();

    @Override
    public Triage save(Triage triage) {
        triages.add(triage);
        return triage;
    }

    @Override
    public Optional<Triage> findById(UUID id) {
        return triages.stream().filter(triage -> triage.getId().equals(id)).findFirst();
    }

    @Override
    public Optional<Triage> findByVisitId(UUID visitId) {
        return triages.stream().filter(triage -> triage.getVisitId().equals(visitId)).findFirst();
    }

    @Override
    public List<Triage> findAll() {
        return List.copyOf(triages);
    }
}
