package br.com.sisa.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.sisa.application.ports.out.PatientRepository;
import br.com.sisa.application.ports.out.ServiceTypeRepository;
import br.com.sisa.application.ports.out.VisitRepository;
import br.com.sisa.application.usecases.reception.commands.CheckInVisitCommand;
import br.com.sisa.domain.patient.Patient;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.ServiceTypeNotFoundException;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.reception.VisitNotFoundException;

class VisitServiceTest {

    private final ServiceType clinicoGeral = new ServiceType(UUID.randomUUID(), "CG", "Clínico Geral");
    private final ServiceType ortopedia = new ServiceType(UUID.randomUUID(), "ORT", "Ortopedia");

    private final List<Patient> savedPatients = new ArrayList<>();
    private final List<Visit> savedVisits = new ArrayList<>();

    private final PatientRepository inMemoryPatientRepository = new PatientRepository() {
        @Override
        public Patient save(Patient patient) {
            savedPatients.add(patient);
            return patient;
        }

        @Override
        public Optional<Patient> findByCpf(String cpf) {
            return savedPatients.stream().filter(patient -> patient.getCpf().equals(cpf)).findFirst();
        }
    };

    private final ServiceTypeRepository inMemoryServiceTypeRepository = new ServiceTypeRepository() {
        @Override
        public Optional<ServiceType> findByCode(String code) {
            return List.of(clinicoGeral, ortopedia).stream()
                    .filter(serviceType -> serviceType.code().equals(code))
                    .findFirst();
        }

        @Override
        public List<ServiceType> findAll() {
            return List.of(clinicoGeral, ortopedia);
        }
    };

    private final VisitRepository inMemoryVisitRepository = new VisitRepository() {
        @Override
        public Visit save(Visit visit) {
            savedVisits.add(visit);
            return visit;
        }

        @Override
        public Optional<Visit> findById(UUID id) {
            return savedVisits.stream().filter(visit -> visit.getId().equals(id)).findFirst();
        }

        @Override
        public List<Visit> findAll() {
            return List.copyOf(savedVisits);
        }

        @Override
        public int countByServiceTypeAndDate(UUID serviceTypeId, LocalDate date) {
            return (int) savedVisits.stream()
                    .filter(visit -> visit.getServiceTypeId().equals(serviceTypeId))
                    .filter(visit -> visit.getArrivedAt().toLocalDate().equals(date))
                    .count();
        }
    };

    private final VisitService visitService = new VisitService(
            inMemoryVisitRepository, inMemoryPatientRepository, inMemoryServiceTypeRepository);

    @Test
    void shouldRegisterNewPatientAndGenerateFirstCallCodeForServiceType() {
        CheckInVisitCommand command = new CheckInVisitCommand("111.111.111-11", "Maria Silva", 34, "F", "CG");

        Visit visit = visitService.create(command);

        assertThat(visit.getId()).isNotNull();
        assertThat(visit.getCallCode()).isEqualTo("CG001");
        assertThat(savedPatients).hasSize(1);
        assertThat(savedPatients.get(0).getCpf()).isEqualTo("111.111.111-11");
    }

    @Test
    void shouldReuseExistingPatientByCpf() {
        visitService.create(new CheckInVisitCommand("222.222.222-22", "João Souza", 40, "M", "CG"));
        Visit second = visitService.create(new CheckInVisitCommand("222.222.222-22", "João Souza", 40, "M", "ORT"));

        assertThat(savedPatients).hasSize(1);
        assertThat(second.getPatientId()).isEqualTo(savedPatients.get(0).getId());
    }

    @Test
    void shouldIncrementCallCodeSequencePerServiceType() {
        visitService.create(new CheckInVisitCommand("333.333.333-33", "Ana Costa", 28, "F", "CG"));
        Visit second = visitService.create(new CheckInVisitCommand("444.444.444-44", "Bruno Lima", 50, "M", "CG"));
        Visit thirdOtherType = visitService.create(
                new CheckInVisitCommand("555.555.555-55", "Carla Reis", 22, "F", "ORT"));

        assertThat(second.getCallCode()).isEqualTo("CG002");
        assertThat(thirdOtherType.getCallCode()).isEqualTo("ORT001");
    }

    @Test
    void shouldThrowExceptionWhenServiceTypeDoesNotExist() {
        CheckInVisitCommand command = new CheckInVisitCommand("666.666.666-66", "Duda Alves", 19, "F", "UNKNOWN");

        assertThrows(ServiceTypeNotFoundException.class, () -> visitService.create(command));
    }

    @Test
    void shouldThrowExceptionWhenVisitDoesNotExist() {
        assertThrows(VisitNotFoundException.class, () -> visitService.findById(UUID.randomUUID()));
    }
}
