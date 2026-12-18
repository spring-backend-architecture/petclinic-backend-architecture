package dev.dmitriirussu.petclinic.resource;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpMethod;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ResourceApiContainerTest {

    private static final String OWNER = "00000000-0000-0000-0000-000000000001";
    private static final String OTHER = "00000000-0000-0000-0000-000000000002";

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:19");


    @Autowired MockMvc mvc;

    private static RequestPostProcessor as(String role) {
        return jwt().jwt(j -> j.subject(OWNER))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    private static MockHttpServletRequestBuilder visit(int petId, LocalDateTime startsAt) {
        return post("/api/1/owners/{ownerId}/pets/{petId}/visits", OWNER, petId)
                .with(as("USER"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"vetId": 1, "startsAt": "%s", "description": "checkup"}
                        """.formatted(startsAt));
    }

    private static LocalDateTime nextWeek() {
        return LocalDate.now().plusWeeks(1).atTime(10, 0);
    }

    @Test
    void userCannotReadAnotherOwner() throws Exception {
        mvc.perform(get("/api/1/owners/{ownerId}", OTHER).with(as("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void cannotBookVisitForForeignPet() throws Exception {
        mvc.perform(visit(2, nextWeek())).andExpect(status().isNotFound());
    }

    @Test
    void doubleBookingIsConflict() throws Exception {
        mvc.perform(visit(1, nextWeek())).andExpect(status().isCreated());
        mvc.perform(visit(1, nextWeek())).andExpect(status().isConflict());
    }

    @ParameterizedTest
    @CsvSource({
            "/owners/{ownerId},                     $.firstName $.pets[0].visits",
            "/owners/{ownerId}/edit,                $.firstName $.telephone",
            "/owners/search,                        $.content[0].petNames $.page.totalElements",
            "/owners/{ownerId}/pets/new,            $.ownerId $.types",
            "/owners/{ownerId}/pets/1/edit,         $.name $.birthDate $.types",
            "/owners/{ownerId}/pets/1/visits/new,   $.petName $.visits",
            "/vets,                                 $[0].specialty",
            "/vets/1,                               $.specialty",
            "/vets/1/slots?date=2030-01-01,         $[0].startsAt $[0].free"
    })
    void responseKeepsItsShape(String path, String fields) throws Exception {
        var result = mvc.perform(get("/api/1" + path, OWNER).with(as("ADMIN")))
                .andExpect(status().isOk());
        for (String field : fields.split(" ")) {
            result.andExpect(jsonPath(field).exists());
        }
    }

    @ParameterizedTest
    @CsvSource({
            "00000000-0000-0000-0000-000000000099, POST, /owners,           201",
            "00000000-0000-0000-0000-000000000001, PUT,  /owners/{ownerId}, 204"
    })
    void savesOwner(String subject, String method, String path, int expected) throws Exception {
        mvc.perform(request(HttpMethod.valueOf(method), "/api/1" + path, subject)
                        .with(jwt().jwt(j -> j.subject(subject))
                                .authorities(new SimpleGrantedAuthority("ROLE_USER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"firstName": "John", "lastName": "Doe", "street": "Main St. 1",
                             "city": "Madison", "telephone": "0000000099"}
                            """))
                .andExpect(status().is(expected));
    }

    @ParameterizedTest
    @CsvSource({
            "POST, /owners/{ownerId}/pets,   201",
            "PUT,  /owners/{ownerId}/pets/1, 204",
            "PUT,  /owners/{ownerId}/pets/2, 404"
    })
    void savesOnlyOwnPet(String method, String path, int expected) throws Exception {
        mvc.perform(request(HttpMethod.valueOf(method), "/api/1" + path, OWNER)
                        .with(as("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"name": "Rex", "birthDate": "2020-01-01", "type": "Dog"}
                            """))
                .andExpect(status().is(expected));
    }

    @ParameterizedTest
    @CsvSource({
            "'',  1, 10, 5",
            "'',  2, 10, 5",
            "dav, 1,  2, 2",
            "zzz, 1,  0, 0"
    })
    void searchFiltersAndPaginates(String prefix, String page, int total, int onPage) throws Exception {
        mvc.perform(get("/api/1/owners/search")
                        .param("lastNamePrefix", prefix)
                        .param("page", page)
                        .with(as("ADMIN")))
                .andExpect(jsonPath("$.page.totalElements").value(total))
                .andExpect(jsonPath("$.content.length()").value(onPage));
    }

    @Test
    void pageBelowOneIsRejected() throws Exception {
        mvc.perform(get("/api/1/owners/search").param("page", "0").with(as("ADMIN")))
                .andExpect(status().isBadRequest());
    }
}