package br.com.sisa.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.sisa.application.ports.out.TriageRepository;
import br.com.sisa.application.usecases.triage.commands.CreateTriageCommand;
import br.com.sisa.domain.triage.Triage;
import br.com.sisa.domain.triage.TriageColor;
import br.com.sisa.domain.triage.TriageNotFoundException;

class TriageServiceTest {

    private final List<Triage> savedTriages = new ArrayList<>();

    private final TriageRepository inMemoryRepository = new TriageRepository() {
        @Override
        public Triage save(Triage triage) {
            savedTriages.add(triage);
            return triage;
        }

        @Override
        public Optional<Triage> findById(UUID id) {
            return savedTriages.stream().filter(triage -> triage.getId().equals(id)).findFirst();
        }

        @Override
        public Optional<Triage> findByVisitId(UUID visitId) {
            return savedTriages.stream().filter(triage -> triage.getVisitId().equals(visitId)).findFirst();
        }

        @Override
        public List<Triage> findAll() {
            return List.copyOf(savedTriages);
        }
    };

    private final TriageService triageService = new TriageService(inMemoryRepository);

    @Test
    void shouldCreateAndRetrieveATriage() {
        UUID visitId = UUID.randomUUID();
        CreateTriageCommand command = new CreateTriageCommand(
                visitId, "Dor abdominal intensa", TriageColor.ORANGE, "Dor Abdominal", "Enf. João", "123456");

        Triage created = triageService.create(command);

        assertThat(created.getId()).isNotNull();
        assertThat(triageService.findById(created.getId()).getVisitId()).isEqualTo(visitId);
        assertThat(triageService.list()).hasSize(1);
    }

    @Test
    void shouldThrowExceptionWhenTriageDoesNotExist() {
        assertThrows(TriageNotFoundException.class,
                () -> triageService.findById(UUID.randomUUID()));
    }
}
