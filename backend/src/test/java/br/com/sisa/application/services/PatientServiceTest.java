package br.com.sisa.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.sisa.application.common.PageResult;
import br.com.sisa.application.ports.out.PatientRepository;
import br.com.sisa.application.ports.out.VisitRepository;
import br.com.sisa.application.usecases.patient.commands.PatientCommand;
import br.com.sisa.application.usecases.reception.VisitDetails;
import br.com.sisa.domain.patient.DuplicatePatientCpfException;
import br.com.sisa.domain.patient.InvalidCpfException;
import br.com.sisa.domain.patient.Patient;
import br.com.sisa.domain.patient.PatientNotFoundException;
import br.com.sisa.domain.reception.Visit;

class PatientServiceTest {

    private final PatientRepository patientRepository = mock(PatientRepository.class);
    private final VisitRepository visitRepository = mock(VisitRepository.class);
    private final PatientService patientService = new PatientService(patientRepository, visitRepository);

    private final Patient maria = Patient.register("123.456.789-01", "Maria Silva", 34, "feminino");

    PatientServiceTest() {
        when(patientRepository.save(any())).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void shouldCreatePatientWithNormalizedCpf() {
        when(patientRepository.findByCpf("123.456.789-01")).thenReturn(Optional.empty());

        Patient created = patientService.create(new PatientCommand("12345678901", "  Maria Silva ", 34, "feminino"));

        assertThat(created.getCpf()).isEqualTo("123.456.789-01");
        assertThat(created.getPatientName()).isEqualTo("Maria Silva");
    }

    @Test
    void shouldRejectCreatingPatientWithExistingCpf() {
        when(patientRepository.findByCpf("123.456.789-01")).thenReturn(Optional.of(maria));

        assertThrows(DuplicatePatientCpfException.class,
                () -> patientService.create(new PatientCommand("123.456.789-01", "Outra", 20, "feminino")));
    }

    @Test
    void shouldRejectInvalidCpf() {
        assertThrows(InvalidCpfException.class,
                () -> patientService.create(new PatientCommand("123", "Maria", 20, "feminino")));
    }

    @Test
    void shouldUpdatePatientKeepingTheSameId() {
        when(patientRepository.findById(maria.getId())).thenReturn(Optional.of(maria));
        when(patientRepository.findByCpf("123.456.789-01")).thenReturn(Optional.of(maria));

        Patient updated = patientService.update(
                maria.getId(), new PatientCommand("123.456.789-01", "Maria Souza", 35, "feminino"));

        assertThat(updated.getId()).isEqualTo(maria.getId());
        assertThat(updated.getPatientName()).isEqualTo("Maria Souza");
        assertThat(updated.getAge()).isEqualTo(35);
    }

    @Test
    void shouldRejectUpdatingToACpfOwnedByAnotherPatient() {
        Patient other = Patient.register("987.654.321-00", "João", 40, "masculino");
        when(patientRepository.findById(maria.getId())).thenReturn(Optional.of(maria));
        when(patientRepository.findByCpf("987.654.321-00")).thenReturn(Optional.of(other));

        assertThrows(DuplicatePatientCpfException.class, () -> patientService.update(
                maria.getId(), new PatientCommand("987.654.321-00", "Maria", 34, "feminino")));
    }

    @Test
    void shouldThrowWhenPatientDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(patientRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(PatientNotFoundException.class, () -> patientService.findById(id));
        assertThrows(PatientNotFoundException.class, () -> patientService.update(
                id, new PatientCommand("123.456.789-01", "Maria", 34, "feminino")));
    }

    @Test
    void shouldFindByCpfInAnyFormat() {
        when(patientRepository.findByCpf("123.456.789-01")).thenReturn(Optional.of(maria));

        assertThat(patientService.findByCpf("12345678901")).isSameAs(maria);
    }

    @Test
    void shouldBoundPagingAndTrimTheQuery() {
        when(patientRepository.search(any(), org.mockito.ArgumentMatchers.anyInt(),
                org.mockito.ArgumentMatchers.anyInt()))
                .thenReturn(new PageResult<>(List.of(maria), 0, 100, 1));

        patientService.search("  maria ", -3, 5000);

        verify(patientRepository).search("maria", 0, 100);
    }

    @Test
    void shouldListThePatientsVisitsWithTheirOwnDetails() {
        Visit visit = Visit.checkIn(maria.getId(), UUID.randomUUID(), "001", LocalDateTime.now());
        when(patientRepository.findById(maria.getId())).thenReturn(Optional.of(maria));
        when(visitRepository.findByPatientId(maria.getId())).thenReturn(List.of(visit));

        List<VisitDetails> visits = patientService.visits(maria.getId());

        assertThat(visits).singleElement().satisfies(details -> {
            assertThat(details.visit()).isSameAs(visit);
            assertThat(details.patientName()).isEqualTo("Maria Silva");
        });
    }
}
