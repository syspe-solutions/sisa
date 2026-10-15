package br.com.sisa.application.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import br.com.sisa.application.ports.out.ClinicRepository;
import br.com.sisa.application.usecases.clinic.commands.ClinicCommand;
import br.com.sisa.domain.clinic.Clinic;
import br.com.sisa.domain.clinic.ClinicNotConfiguredException;
import br.com.sisa.domain.clinic.InvalidCnesException;
import br.com.sisa.domain.clinic.InvalidCnpjException;

class ClinicServiceTest {

    private Clinic stored;

    private final ClinicRepository clinicRepository = new ClinicRepository() {
        @Override
        public Optional<Clinic> find() {
            return Optional.ofNullable(stored);
        }

        @Override
        public Clinic save(Clinic clinic) {
            stored = clinic;
            return clinic;
        }
    };

    private final ClinicService service = new ClinicService(clinicRepository);

    @Test
    void shouldFailWhileTheClinicIsNotConfigured() {
        assertThrows(ClinicNotConfiguredException.class, service::get);
    }

    @Test
    void shouldCreateTheClinicAndNormalizeItsDocuments() {
        Clinic clinic = service.update(new ClinicCommand(" Clínica Vida ", "12345678000195", "123-4567"));

        assertThat(clinic.name()).isEqualTo("Clínica Vida");
        assertThat(clinic.cnpj()).isEqualTo("12.345.678/0001-95");
        assertThat(clinic.cnes()).isEqualTo("1234567");
        assertThat(service.get()).isEqualTo(clinic);
    }

    @Test
    void shouldUpdateTheSameClinicInsteadOfCreatingAnother() {
        Clinic first = service.update(new ClinicCommand("Clínica Vida", null, null));

        Clinic second = service.update(new ClinicCommand("Clínica Nova", "", " "));

        assertThat(second.id()).isEqualTo(first.id());
        assertThat(second.cnpj()).isNull();
        assertThat(second.cnes()).isNull();
    }

    @Test
    void shouldRejectMalformedDocuments() {
        assertThrows(InvalidCnpjException.class, () -> service.update(new ClinicCommand("Clínica", "123", null)));
        assertThrows(InvalidCnesException.class, () -> service.update(new ClinicCommand("Clínica", null, "12")));
    }
}
