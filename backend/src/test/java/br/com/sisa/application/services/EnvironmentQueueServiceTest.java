package br.com.sisa.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.sisa.application.usecases.environment.QueuedVisit;
import br.com.sisa.domain.environment.Environment;
import br.com.sisa.domain.environment.EnvironmentNotFoundException;
import br.com.sisa.domain.environment.EnvironmentType;
import br.com.sisa.domain.patient.Patient;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.domain.triage.Triage;
import br.com.sisa.domain.triage.TriageColor;
import br.com.sisa.testsupport.InMemoryEnvironmentRepository;
import br.com.sisa.testsupport.InMemoryPatientRepository;
import br.com.sisa.testsupport.InMemoryServiceTypeRepository;
import br.com.sisa.testsupport.InMemoryTriageRepository;
import br.com.sisa.testsupport.InMemoryVisitRepository;

class EnvironmentQueueServiceTest {

    private final InMemoryEnvironmentRepository environmentRepository = new InMemoryEnvironmentRepository();
    private final InMemoryServiceTypeRepository serviceTypeRepository = new InMemoryServiceTypeRepository();
    private final InMemoryVisitRepository visitRepository = new InMemoryVisitRepository();
    private final InMemoryPatientRepository patientRepository = new InMemoryPatientRepository();
    private final InMemoryTriageRepository triageRepository = new InMemoryTriageRepository();

    private final EnvironmentQueueService service = new EnvironmentQueueService(environmentRepository,
            serviceTypeRepository, visitRepository, patientRepository, triageRepository);

    private final ServiceType general = serviceTypeRepository.save(new ServiceType(UUID.randomUUID(), "CG", "Clínico Geral"));
    private final ServiceType exams = serviceTypeRepository.save(new ServiceType(UUID.randomUUID(), "EXA", "Exames"));

    private Environment environment(EnvironmentType type, Set<UUID> serviceTypeIds) {
        return environmentRepository.save(new Environment(UUID.randomUUID(), type.name(), type, true, serviceTypeIds));
    }

    private Visit waiting(ServiceType serviceType, String code, int minutesAgo, EnvironmentType destination) {
        Patient patient = patientRepository.save(Patient.register(code + "-cpf", "Paciente " + code, 30, "F"));
        Visit visit = Visit.checkIn(patient.getId(), serviceType.id(), code, LocalDateTime.now().minusMinutes(minutesAgo));
        return visitRepository.save(destination == null ? visit : visit.forwardTo(destination));
    }

    @Test
    void shouldListOnlyVisitsRoutedToTheEnvironmentsKind() {
        Environment room = environment(EnvironmentType.CONSULTATION_ROOM, Set.of());
        waiting(general, "001", 10, EnvironmentType.CONSULTATION_ROOM);
        waiting(general, "002", 20, EnvironmentType.COLLECTION_ROOM);
        waiting(general, "003", 5, null);

        List<QueuedVisit> queue = service.queue(room.id());

        assertThat(queue).extracting(QueuedVisit::callCode).containsExactly("001", "003");
    }

    @Test
    void shouldListOnlyServiceTypesTheEnvironmentAttends() {
        Environment room = environment(EnvironmentType.CONSULTATION_ROOM, Set.of(general.id()));
        waiting(general, "001", 10, null);
        waiting(exams, "002", 20, null);

        assertThat(service.queue(room.id())).extracting(QueuedVisit::callCode).containsExactly("001");
    }

    @Test
    void shouldOrderByRiskThenArrival() {
        Environment room = environment(EnvironmentType.CONSULTATION_ROOM, Set.of());
        Visit green = waiting(general, "001", 30, null);
        Visit red = waiting(general, "002", 1, null);
        waiting(general, "003", 20, null);
        waiting(general, "004", 40, null);
        triageRepository.save(Triage.classify(green.getId(), "Queixa", TriageColor.GREEN, "Fluxo", "Enf", "1"));
        triageRepository.save(Triage.classify(red.getId(), "Queixa", TriageColor.RED, "Fluxo", "Enf", "1"));

        assertThat(service.queue(room.id())).extracting(QueuedVisit::callCode)
                .containsExactly("002", "001", "004", "003");
    }

    @Test
    void shouldFailForAnUnknownEnvironment() {
        assertThrows(EnvironmentNotFoundException.class, () -> service.queue(UUID.randomUUID()));
    }
}
