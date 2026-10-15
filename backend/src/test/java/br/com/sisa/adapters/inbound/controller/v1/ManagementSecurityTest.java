package br.com.sisa.adapters.inbound.controller.v1;

import static br.com.sisa.testsupport.Sessions.signedInAs;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.sisa.application.common.PageResult;
import br.com.sisa.application.ports.out.AccountRepository;
import br.com.sisa.application.usecases.account.ListRolesUseCase;
import br.com.sisa.application.usecases.account.UserManagementUseCase;
import br.com.sisa.application.usecases.patient.PatientManagementUseCase;
import br.com.sisa.application.usecases.clinic.ClinicManagementUseCase;
import br.com.sisa.application.usecases.environment.EnvironmentManagementUseCase;
import br.com.sisa.application.usecases.environment.EnvironmentQueueUseCase;
import br.com.sisa.application.usecases.reception.VisitDetails;
import br.com.sisa.application.usecases.reception.VisitFlowUseCase;
import br.com.sisa.application.usecases.reception.VisitJourneyUseCase;
import br.com.sisa.application.usecases.reception.ListServiceTypesUseCase;
import br.com.sisa.application.usecases.reception.ServiceTypeManagementUseCase;
import br.com.sisa.domain.account.DuplicateUserException;
import br.com.sisa.domain.account.Role;
import br.com.sisa.domain.account.SelfLockoutException;
import br.com.sisa.domain.account.UserAccount;
import br.com.sisa.domain.account.WeakPasswordException;
import br.com.sisa.domain.clinic.Clinic;
import br.com.sisa.domain.patient.DuplicatePatientCpfException;
import br.com.sisa.domain.patient.InvalidCpfException;
import br.com.sisa.domain.patient.Patient;
import br.com.sisa.domain.patient.PatientNotFoundException;
import br.com.sisa.domain.reception.ServiceType;
import br.com.sisa.domain.reception.ServiceTypeInUseException;
import br.com.sisa.domain.reception.Visit;
import br.com.sisa.infrastructure.security.SecurityConfig;

/** Access rules and HTTP mapping of the management endpoints (patients, users, roles, service types). */
@WebMvcTest({PatientController.class, UserController.class, RoleController.class, ServiceTypeController.class,
        EnvironmentController.class, ClinicController.class, VisitFlowController.class})
@Import(SecurityConfig.class)
class ManagementSecurityTest {

    // Needed by the security slice, which re-reads the signed-in user on every request.
    @MockitoBean
    private AccountRepository accountRepository;

    @MockitoBean
    private PatientManagementUseCase patientManagementUseCase;

    @MockitoBean
    private UserManagementUseCase userManagementUseCase;

    @MockitoBean
    private ListRolesUseCase listRolesUseCase;

    @MockitoBean
    private ListServiceTypesUseCase listServiceTypesUseCase;

    @MockitoBean
    private ServiceTypeManagementUseCase serviceTypeManagementUseCase;

    @MockitoBean
    private EnvironmentManagementUseCase environmentManagementUseCase;

    @MockitoBean
    private EnvironmentQueueUseCase environmentQueueUseCase;

    @MockitoBean
    private ClinicManagementUseCase clinicManagementUseCase;

    @MockitoBean
    private VisitFlowUseCase visitFlowUseCase;

    @MockitoBean
    private VisitJourneyUseCase visitJourneyUseCase;

    @Autowired
    private MockMvc mockMvc;

    private static final UUID ACTOR_ID = UUID.randomUUID();

    private static final String PATIENT_JSON = """
            {"cpf": "12345678901", "patientName": "Maria Silva", "age": 34, "sex": "feminino"}
            """;

    // ---- who may call what -------------------------------------------------------------------

    @Test
    void shouldRequireLoginForUsersRolesAndPatients() throws Exception {
        mockMvc.perform(get("/api/v1/users")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/roles")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/patients")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/service-types").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"EXA\",\"name\":\"Exames\"}")).andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectStateChangingRequestsWithoutACsrfToken() throws Exception {
        mockMvc.perform(post("/api/v1/patients").with(signedInAs(accountRepository, "recepcao"))
                        .contentType(MediaType.APPLICATION_JSON).content(PATIENT_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldKeepTheServiceTypeListingPublicForTheTotem() throws Exception {
        given(listServiceTypesUseCase.list()).willReturn(List.of());

        mockMvc.perform(get("/api/v1/service-types")).andExpect(status().isOk());
    }

    @Test
    void shouldReserveUsersRolesAndServiceTypeChangesForAdmins() throws Exception {
        mockMvc.perform(get("/api/v1/users").with(signedInAs(accountRepository, "enfermagem")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/roles").with(signedInAs(accountRepository, "recepcao")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/service-types").with(csrf()).with(signedInAs(accountRepository, "recepcao"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"EXA\",\"name\":\"Exames\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/service-types/" + UUID.randomUUID()).with(csrf())
                        .with(signedInAs(accountRepository, "medicina")))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldLetClinicalAndFrontDeskStaffUsePatientsButNotUsersWithoutAnyRole() throws Exception {
        given(patientManagementUseCase.search(any(), any(), any())).willReturn(new PageResult<>(List.of(), 0, 20, 0));

        for (String authority : List.of("recepcao", "enfermagem", "medicina", "admin")) {
            mockMvc.perform(get("/api/v1/patients").with(signedInAs(accountRepository, authority)))
                    .andExpect(status().isOk());
        }
        mockMvc.perform(get("/api/v1/patients").with(signedInAs(accountRepository))).andExpect(status().isForbidden());
    }

    @Test
    void shouldLetStaffReadEnvironmentsButOnlyAdminsChangeThem() throws Exception {
        given(environmentManagementUseCase.list()).willReturn(List.of());
        String json = "{\"name\":\"Sala 1\",\"type\":\"COLLECTION_ROOM\"}";

        mockMvc.perform(get("/api/v1/environments")).andExpect(status().isUnauthorized());
        for (String authority : List.of("recepcao", "enfermagem", "medicina", "admin")) {
            mockMvc.perform(get("/api/v1/environments").with(signedInAs(accountRepository, authority)))
                    .andExpect(status().isOk());
        }
        mockMvc.perform(get("/api/v1/environments").with(signedInAs(accountRepository)))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/environments").with(csrf()).with(signedInAs(accountRepository, "medicina"))
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/environments/" + UUID.randomUUID()).with(csrf())
                        .with(signedInAs(accountRepository, "recepcao")))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldLetStaffReadAnEnvironmentQueue() throws Exception {
        UUID environmentId = UUID.randomUUID();
        given(environmentQueueUseCase.queue(environmentId)).willReturn(List.of());

        mockMvc.perform(get("/api/v1/environments/" + environmentId + "/queue"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/environments/" + environmentId + "/queue")
                        .with(signedInAs(accountRepository, "medicina")))
                .andExpect(status().isOk());
    }

    @Test
    void shouldKeepTheClinicNamePublicButReserveChangesForAdmins() throws Exception {
        given(clinicManagementUseCase.get()).willReturn(new Clinic(UUID.randomUUID(), "Clínica Vida", null, null));
        String json = "{\"name\":\"Clínica Nova\"}";

        mockMvc.perform(get("/api/v1/clinic")).andExpect(status().isOk());
        mockMvc.perform(put("/api/v1/clinic").with(csrf()).with(signedInAs(accountRepository, "recepcao"))
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldLetStaffMoveVisitsButNotPeopleWithoutARole() throws Exception {
        UUID visitId = UUID.randomUUID();
        Visit called = Visit.checkIn(UUID.randomUUID(), UUID.randomUUID(), "001", LocalDateTime.now())
                .call(LocalDateTime.now(), null);
        given(visitFlowUseCase.forward(any(), any())).willReturn(new VisitDetails(called, "Maria", 30, "F"));

        mockMvc.perform(post("/api/v1/visits/" + visitId + "/forward").with(csrf())
                        .with(signedInAs(accountRepository, "enfermagem"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"destination\":\"COLLECTION_ROOM\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/visits/" + visitId + "/forward").with(csrf())
                        .with(signedInAs(accountRepository))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"destination\":\"COLLECTION_ROOM\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/visits/" + visitId + "/finish").with(csrf()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldLetStaffReadAVisitJourney() throws Exception {
        UUID visitId = UUID.randomUUID();
        given(visitJourneyUseCase.journey(visitId)).willReturn(List.of());

        mockMvc.perform(get("/api/v1/visits/" + visitId + "/journey")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/visits/" + visitId + "/journey").with(signedInAs(accountRepository, "medicina")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/visits/" + visitId + "/journey").with(signedInAs(accountRepository)))
                .andExpect(status().isForbidden());
    }

    // ---- patients ----------------------------------------------------------------------------

    @Test
    void shouldCreatePatient() throws Exception {
        Patient created = Patient.register("123.456.789-01", "Maria Silva", 34, "feminino");
        given(patientManagementUseCase.create(any())).willReturn(created);

        mockMvc.perform(post("/api/v1/patients").with(csrf()).with(signedInAs(accountRepository, "recepcao"))
                        .contentType(MediaType.APPLICATION_JSON).content(PATIENT_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cpf").value("123.456.789-01"))
                .andExpect(jsonPath("$.patientName").value("Maria Silva"));
    }

    @Test
    void shouldValidatePatientPayload() throws Exception {
        mockMvc.perform(post("/api/v1/patients").with(csrf()).with(signedInAs(accountRepository, "recepcao"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cpf\": \"\", \"patientName\": \"M\", \"age\": 500, \"sex\": \"feminino\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldMapPatientErrors() throws Exception {
        given(patientManagementUseCase.create(any())).willThrow(new DuplicatePatientCpfException("123.456.789-01"));
        mockMvc.perform(post("/api/v1/patients").with(csrf()).with(signedInAs(accountRepository, "recepcao"))
                .contentType(MediaType.APPLICATION_JSON).content(PATIENT_JSON)).andExpect(status().isConflict());

        given(patientManagementUseCase.findByCpf("123")).willThrow(new InvalidCpfException("123"));
        mockMvc.perform(get("/api/v1/patients/by-cpf/123").with(signedInAs(accountRepository, "recepcao")))
                .andExpect(status().isBadRequest());

        UUID id = UUID.randomUUID();
        given(patientManagementUseCase.findById(id)).willThrow(new PatientNotFoundException(id.toString()));
        mockMvc.perform(get("/api/v1/patients/" + id).with(signedInAs(accountRepository, "recepcao")))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnAPageOfPatients() throws Exception {
        Patient maria = Patient.register("123.456.789-01", "Maria Silva", 34, "feminino");
        given(patientManagementUseCase.search("maria", 1, 10))
                .willReturn(new PageResult<>(List.of(maria), 1, 10, 11));

        mockMvc.perform(get("/api/v1/patients?query=maria&page=1&size=10")
                        .with(signedInAs(accountRepository, "enfermagem")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].patientName").value("Maria Silva"))
                .andExpect(jsonPath("$.totalElements").value(11))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    // ---- users -------------------------------------------------------------------------------

    @Test
    void shouldCreateUserWithATemporaryPassword() throws Exception {
        Role nursing = new Role(UUID.randomUUID(), "Enfermagem", List.of("enfermagem"));
        UserAccount created = UserAccount.register("Camila", "camila@clinica.com", null, null, List.of(nursing));
        given(userManagementUseCase.create(any())).willReturn(created);

        mockMvc.perform(post("/api/v1/users").with(csrf()).with(signedInAs(accountRepository, "admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Camila\",\"email\":\"camila@clinica.com\",\"temporaryPassword\":\"provisoria1\","
                                + "\"roleIds\":[\"" + nursing.id() + "\"]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("camila@clinica.com"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.mustChangePassword").value(true))
                .andExpect(jsonPath("$.roles[0].authorities[0]").value("enfermagem"))
                .andExpect(jsonPath("$.temporaryPassword").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void shouldRequireATemporaryPasswordAndAValidEmailWhenCreatingAUser() throws Exception {
        mockMvc.perform(post("/api/v1/users").with(csrf()).with(signedInAs(accountRepository, "admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Camila\",\"email\":\"camila@clinica.com\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/users").with(csrf()).with(signedInAs(accountRepository, "admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Camila\",\"email\":\"not-an-email\",\"temporaryPassword\":\"provisoria1\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldMapUserConflictsAndWeakPasswords() throws Exception {
        given(userManagementUseCase.create(any())).willThrow(new DuplicateUserException("dup"));
        mockMvc.perform(post("/api/v1/users").with(csrf()).with(signedInAs(accountRepository, "admin"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Camila\",\"email\":\"camila@clinica.com\",\"temporaryPassword\":\"provisoria1\"}"))
                .andExpect(status().isConflict());

        given(userManagementUseCase.deactivate(ACTOR_ID, ACTOR_ID)).willThrow(new SelfLockoutException("self"));
        mockMvc.perform(post("/api/v1/users/" + ACTOR_ID + "/deactivate").with(csrf())
                        .with(signedInAs(accountRepository, ACTOR_ID, "admin")))
                .andExpect(status().isConflict());

        UUID target = UUID.randomUUID();
        org.mockito.BDDMockito.willThrow(new WeakPasswordException("curta"))
                .given(userManagementUseCase).resetPassword(target, "123");
        mockMvc.perform(post("/api/v1/users/" + target + "/reset-password").with(csrf())
                        .with(signedInAs(accountRepository, "admin"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"temporaryPassword\":\"123\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldResetAPassword() throws Exception {
        UUID target = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/users/" + target + "/reset-password").with(csrf())
                        .with(signedInAs(accountRepository, "admin"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"temporaryPassword\":\"nova-provisoria\"}"))
                .andExpect(status().isNoContent());

        org.mockito.Mockito.verify(userManagementUseCase).resetPassword(target, "nova-provisoria");
    }

    @Test
    void shouldPassTheSignedInUserAsActorWhenDeactivatingAndUpdating() throws Exception {
        UUID target = UUID.randomUUID();
        UserAccount user = UserAccount.register("Camila", "camila@clinica.com", null, null, List.of());
        given(userManagementUseCase.deactivate(ACTOR_ID, target)).willReturn(user.withActive(false));
        given(userManagementUseCase.update(any(), any(), any())).willReturn(user);

        mockMvc.perform(post("/api/v1/users/" + target + "/deactivate").with(csrf())
                        .with(signedInAs(accountRepository, ACTOR_ID, "admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
        mockMvc.perform(put("/api/v1/users/" + target).with(csrf()).with(signedInAs(accountRepository, "admin"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Camila Torres\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldListRolesForAdmins() throws Exception {
        given(listRolesUseCase.list()).willReturn(List.of(new Role(UUID.randomUUID(), "Medicina", List.of("medicina"))));

        mockMvc.perform(get("/api/v1/roles").with(signedInAs(accountRepository, "admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Medicina"));
    }

    // ---- service types -----------------------------------------------------------------------

    @Test
    void shouldCreateServiceTypeAsAdmin() throws Exception {
        given(serviceTypeManagementUseCase.create(any()))
                .willReturn(new ServiceType(UUID.randomUUID(), "EXA", "Exames"));

        mockMvc.perform(post("/api/v1/service-types").with(csrf()).with(signedInAs(accountRepository, "admin"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"exa\",\"name\":\"Exames\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("EXA"));
    }

    @Test
    void shouldValidateServiceTypeCode() throws Exception {
        mockMvc.perform(post("/api/v1/service-types").with(csrf()).with(signedInAs(accountRepository, "admin"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"E X!\",\"name\":\"Exames\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRefuseToDeleteAServiceTypeInUse() throws Exception {
        UUID id = UUID.randomUUID();
        org.mockito.BDDMockito.willThrow(new ServiceTypeInUseException("CG"))
                .given(serviceTypeManagementUseCase).delete(id);

        mockMvc.perform(delete("/api/v1/service-types/" + id).with(csrf()).with(signedInAs(accountRepository, "admin")))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldDeleteAServiceTypeAsAdmin() throws Exception {
        mockMvc.perform(delete("/api/v1/service-types/" + UUID.randomUUID()).with(csrf())
                        .with(signedInAs(accountRepository, "admin")))
                .andExpect(status().isNoContent());
    }
}
