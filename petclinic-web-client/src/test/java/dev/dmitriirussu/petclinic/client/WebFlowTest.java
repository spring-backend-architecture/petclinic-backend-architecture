package dev.dmitriirussu.petclinic.client;

import dev.dmitriirussu.petclinic.client.infrastructure.OwnerClient;
import dev.dmitriirussu.petclinic.client.infrastructure.PetClient;
import dev.dmitriirussu.petclinic.client.infrastructure.VetClient;
import dev.dmitriirussu.petclinic.client.infrastructure.VisitClient;
import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.form.OwnerEditReadModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.form.PetCreateReadModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.form.PetEditReadModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.form.SlotCreateReadModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.form.VisitCreateReadModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.ownergraph.OwnerListReadModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.ownergraph.OwnerReadModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.ownergraph.PetReadModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.ownergraph.VisitReadModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.ownergraph.page.PageView;
import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.vet.VetReadModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel.OwnerWriteModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel.PetWriteModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel.VisitWriteModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
class WebFlowTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:19");

    private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID OTHER = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final LocalDate BIRTH = LocalDate.of(2020, 1, 1);
    private static final LocalDateTime SLOT = LocalDateTime.of(2030, 1, 1, 10, 0);

    @Autowired MockMvc mvc;

    // Keeps the context from calling the authorization server
    @MockitoBean ClientRegistrationRepository registrations;
    @MockitoBean OwnerClient owners;
    @MockitoBean PetClient pets;
    @MockitoBean VetClient vets;
    @MockitoBean VisitClient visits;

    @BeforeEach
    void stubs() {
        // CHANGED: model types and client method names
        var visit = new VisitReadModel(1, SLOT, "checkup", "James", "Carter");
        var pet = new PetReadModel(1, "Leo", BIRTH, "cat", List.of(visit));
        var vet = new VetReadModel(1, "James", "Carter", "radiology");

        when(owners.find(ID)).thenReturn(new OwnerReadModel(
                ID, "George", "Franklin", "Main St. 1", "Madison", "6085551023", List.of(pet)));
        when(owners.findEditModel(ID)).thenReturn(new OwnerEditReadModel(
                "George", "Franklin", "Main St. 1", "Madison", "6085551023"));
        when(owners.search(any(), anyInt())).thenReturn(page(listItem(ID), listItem(OTHER)));
        when(pets.findCreateModel(ID)).thenReturn(
                new PetCreateReadModel("George", "Franklin", List.of("cat")));
        when(pets.findEditModel(ID, 1)).thenReturn(new PetEditReadModel(
                "Leo", BIRTH, "cat", "George", "Franklin", List.of("cat")));
        when(vets.findAll()).thenReturn(List.of(vet));
        when(vets.findById(1)).thenReturn(vet);
        when(vets.findSlots(anyInt(), any())).thenReturn(List.of(new SlotCreateReadModel(SLOT, true)));
        when(visits.findCreateModel(ID, 1)).thenReturn(new VisitCreateReadModel(
                1, "Leo", BIRTH, "cat", ID, "George", "Franklin", List.of(visit)));
    }

    // Renders every page with real templates: catches model attribute name mismatches
    @ParameterizedTest
    @ValueSource(strings = {
            "/owners/find",
            "/owners/search",
            "/owners/new",
            "/owners/{id}",
            "/owners/{id}/edit",
            "/owners/{id}/pets/new",
            "/owners/{id}/pets/1/edit",
            "/owners/{id}/pets/1/visits/vets",
            "/owners/{id}/pets/1/visits/new?vetId=1&date=2030-01-01",
            "/vets"
    })
    void pageRenders(String path) throws Exception {
        mvc.perform(get(path, ID).with(as("ADMIN")))
                .andExpect(status().isOk());
    }

    // USER has its own navigation in the layout
    @ParameterizedTest
    @ValueSource(strings = {"/owners/{id}", "/vets"})
    void pageRendersForUser(String path) throws Exception {
        mvc.perform(get(path, ID).with(as("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("My page")));
    }

    @Test
    void anonymousIsRedirectedToLogin() throws Exception {
        mvc.perform(get("/owners/{id}", ID))
                .andExpect(status().is3xxRedirection());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/owners/find", "/owners/search"})
    void searchIsAdminOnly(String path) throws Exception {
        mvc.perform(get(path).with(as("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void postWithoutCsrfIsForbidden() throws Exception {
        mvc.perform(post("/owners/new").with(as("USER")))
                .andExpect(status().isForbidden());
        verify(owners, never()).create(any());
    }

    @ParameterizedTest
    @CsvSource({
            "USER,  /auth,      /owners/me",
            "ADMIN, /auth,      /owners/find",
            "USER,  /owners/me, /owners/00000000-0000-0000-0000-000000000001"
    })
    void redirects(String role, String path, String target) throws Exception {
        mvc.perform(get(path).with(as(role)))
                .andExpect(redirectedUrl(target));
    }

    @Test
    void singleSearchResultOpensTheOwner() throws Exception {
        when(owners.search(any(), anyInt())).thenReturn(page(listItem(OTHER)));

        mvc.perform(get("/owners/search").with(as("ADMIN")))
                .andExpect(redirectedUrl("/owners/" + OTHER));
    }

    @Test
    void userWithoutProfileIsSentToCreateForm() throws Exception {
        when(owners.find(ID)).thenThrow(clientError(HttpStatus.NOT_FOUND));

        mvc.perform(get("/owners/{id}", ID).with(as("USER")))
                .andExpect(redirectedUrl("/owners/new"));
    }

    @Test
    void createsOwner() throws Exception {
        mvc.perform(ownerForm("/owners/new"))
                .andExpect(redirectedUrl("/owners/me"))
                .andExpect(flash().attribute("message", "Owner saved successfully"));

        verify(owners).create(ownerWriteModel());
    }

    @Test
    void updatesOwner() throws Exception {
        mvc.perform(ownerForm("/owners/{id}/edit"))
                .andExpect(redirectedUrl("/owners/" + ID))
                .andExpect(flash().attribute("message", "Owner updated successfully"));

        verify(owners).update(ID, ownerWriteModel());
    }

    @Test
    void createsPet() throws Exception {
        mvc.perform(petForm("/owners/{id}/pets"))
                .andExpect(redirectedUrl("/owners/" + ID))
                .andExpect(flash().attribute("message", "Pet saved successfully"));

        verify(pets).create(ID, new PetWriteModel("Leo", BIRTH, "cat")); // CHANGED
    }

    @Test
    void updatesPet() throws Exception {
        mvc.perform(petForm("/owners/{id}/pets/1/edit"))
                .andExpect(redirectedUrl("/owners/" + ID))
                .andExpect(flash().attribute("message", "Pet updated successfully"));

        verify(pets).update(ID, 1, new PetWriteModel("Leo", BIRTH, "cat")); // CHANGED
    }

    @Test
    void createsVisit() throws Exception {
        mvc.perform(post("/owners/{id}/pets/1/visits", ID).with(as("USER")).with(csrf())
                        .param("vetId", "1")
                        .param("startsAt", "2030-01-01T10:00")
                        .param("description", "checkup"))
                .andExpect(redirectedUrl("/owners/" + ID))
                .andExpect(flash().attribute("message", "Visit saved successfully"));

        verify(visits).create(ID, 1, new VisitWriteModel(1, SLOT, "checkup")); // CHANGED
    }

    @Test
    void missingVetRedirectsToVetSelection() throws Exception {
        mvc.perform(post("/owners/{id}/pets/1/visits", ID).with(as("USER")).with(csrf()))
                .andExpect(redirectedUrl("/owners/" + ID + "/pets/1/visits/vets"));

        verify(visits, never()).create(any(), any(), any());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            /owners/new                  | owner/form/owner-create-form
            /owners/{id}/edit            | owner/form/owner-edit-form
            /owners/{id}/pets            | pet/pet-create-form
            /owners/{id}/pets/1/edit     | pet/pet-edit-form
            """)
    void invalidFormIsNotSent(String path, String view) throws Exception {
        mvc.perform(post(path, ID).with(as("USER")).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name(view));

        verify(owners, never()).create(any());
        verify(owners, never()).update(any(), any());
        verify(pets, never()).create(any(), any());
        verify(pets, never()).update(any(), any(), any());
    }

    @Test
    void pastVisitIsNotSent() throws Exception {
        mvc.perform(post("/owners/{id}/pets/1/visits", ID).with(as("USER")).with(csrf())
                        .param("vetId", "1")
                        .param("startsAt", "2000-01-01T10:00")
                        .param("description", "checkup"))
                .andExpect(view().name("visit/visit-create-form"));

        verify(visits, never()).create(any(), any(), any());
    }

    @Test
    void takenSlotReturnsTheForm() throws Exception {
        doThrow(clientError(HttpStatus.CONFLICT)).when(visits).create(any(), any(), any());

        mvc.perform(post("/owners/{id}/pets/1/visits", ID).with(as("USER")).with(csrf())
                        .param("vetId", "1")
                        .param("startsAt", "2030-01-01T10:00")
                        .param("description", "checkup"))
                .andExpect(status().isOk())
                .andExpect(view().name("visit/visit-create-form"))
                .andExpect(model().attribute("error", "This time is already taken, choose another"));
    }

    @Test
    void duplicatePetReturnsTheForm() throws Exception {
        doThrow(clientError(HttpStatus.CONFLICT)).when(pets).create(any(), any());

        mvc.perform(petForm("/owners/{id}/pets"))
                .andExpect(view().name("pet/pet-create-form"))
                .andExpect(model().attribute("error", "Such a pet already exists"));
    }

    @Test
    void duplicatePetOnUpdateReturnsTheForm() throws Exception {
        doThrow(clientError(HttpStatus.CONFLICT)).when(pets).update(any(), any(), any());

        mvc.perform(petForm("/owners/{id}/pets/1/edit"))
                .andExpect(view().name("pet/pet-edit-form"))
                .andExpect(model().attribute("error", "Such a pet already exists"));
    }

    @Test
    void existingProfileReturnsTheForm() throws Exception {
        doThrow(clientError(HttpStatus.CONFLICT)).when(owners).create(any());

        mvc.perform(ownerForm("/owners/new"))
                .andExpect(view().name("owner/form/owner-create-form"))
                .andExpect(model().attribute("error", "Profile already exists"));
    }

    @ParameterizedTest
    @CsvSource({
            "400, Invalid data",
            "401, 'Session expired, please sign in again'",
            "403, Access denied",
            "404, Not found",
            "422, Invalid data",
            "500, Service error"
    })
    void apiErrorShowsErrorPage(int code, String message) throws Exception {
        var status = HttpStatus.valueOf(code);
        when(owners.find(OTHER)).thenThrow(status.is5xxServerError()
                ? serverError(status)
                : clientError(status));

        mvc.perform(get("/owners/{id}", OTHER).with(as("USER")))
                .andExpect(status().is(code))
                .andExpect(view().name("error/error"))
                .andExpect(model().attribute("message", message));
    }

    @Test
    void unavailableApiIs503() throws Exception {
        when(vets.findAll()).thenThrow(new ResourceAccessException("down"));

        mvc.perform(get("/vets").with(as("USER")))
                .andExpect(status().isServiceUnavailable())
                .andExpect(view().name("error/error"));
    }

    private static MockHttpServletRequestBuilder ownerForm(String path) {
        return post(path, ID).with(as("USER")).with(csrf())
                .param("firstName", "John")
                .param("lastName", "Doe")
                .param("street", "Main St. 1")
                .param("city", "Madison")
                .param("telephone", "0000000099");
    }

    // CHANGED: was ownerRequest()
    private static OwnerWriteModel ownerWriteModel() {
        return new OwnerWriteModel("John", "Doe", "Main St. 1", "Madison", "0000000099");
    }

    private static MockHttpServletRequestBuilder petForm(String path) {
        return post(path, ID).with(as("USER")).with(csrf())
                .param("name", "Leo")
                .param("birthDate", "2020-01-01")
                .param("type", "cat");
    }

    private static RequestPostProcessor as(String role) {
        return oidcLogin()
                .idToken(token -> token.subject(ID.toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    // CHANGED: type
    private static OwnerListReadModel listItem(UUID id) {
        return new OwnerListReadModel(
                id, "George", "Franklin", "Main St. 1", "Madison", "6085551023", List.of("Leo"));
    }

    // CHANGED: type
    private static PageView<OwnerListReadModel> page(OwnerListReadModel... items) {
        return new PageView<>(List.of(items), new PageView.Meta(5, 0, items.length, 1));
    }

    private static RestClientResponseException clientError(HttpStatus status) {
        return HttpClientErrorException.create(
                status, status.getReasonPhrase(), HttpHeaders.EMPTY, new byte[0], null);
    }

    private static RestClientResponseException serverError(HttpStatus status) {
        return HttpServerErrorException.create(
                status, status.getReasonPhrase(), HttpHeaders.EMPTY, new byte[0], null);
    }
}