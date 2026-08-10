package br.com.sisa.triage.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.sisa.triage.domain.exception.TriageNotFoundException;
import br.com.sisa.triage.domain.model.Triage;
import br.com.sisa.triage.domain.model.TriageColor;
import br.com.sisa.triage.domain.port.in.CreateTriageCommand;
import br.com.sisa.triage.domain.port.out.TriageRepository;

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
        public List<Triage> findAll() {
            return List.copyOf(savedTriages);
        }
    };

    private final TriageService triageService = new TriageService(inMemoryRepository);

    @Test
    void shouldCreateAndRetrieveATriage() {
        CreateTriageCommand command = new CreateTriageCommand(
                "Maria Silva", "2026-000123", 34, "F", LocalDateTime.now(),
                "Dor abdominal intensa", TriageColor.ORANGE, "Dor Abdominal", "Enf. João", "123456");

        Triage created = triageService.create(command);

        assertThat(created.getId()).isNotNull();
        assertThat(triageService.findById(created.getId()).getPatientName()).isEqualTo("Maria Silva");
        assertThat(triageService.list()).hasSize(1);
    }

    @Test
    void shouldThrowExceptionWhenTriageDoesNotExist() {
        assertThrows(TriageNotFoundException.class,
                () -> triageService.findById(UUID.randomUUID()));
    }
}
