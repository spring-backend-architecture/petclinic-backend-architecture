package dev.dmitriirussu.petclinic.resource;

import dev.dmitriirussu.petclinic.resource.presentation.exception.ErrorDetailsExtractor;
import dev.dmitriirussu.petclinic.resource.presentation.exception.IntegrityPolicy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class IntegrityHandlingContainerTest {

    private static final String OWNER = "00000000-0000-0000-0000-000000000001";
    private static final String OTHER = "00000000-0000-0000-0000-000000000002";
    private static final String VISITS = "/api/1/owners/" + OWNER + "/pets/1/visits";

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:19");

    @Autowired MockMvc mvc;
    @Autowired JdbcClient jdbc;

    // Fails if a CHECK is renamed in a migration but not in IntegrityPolicy.
    @ParameterizedTest(name = "{1}")
    @CsvSource(delimiter = '|', textBlock = """
            update owners set first_name = 'a'                | chk_owner_first_name_length
            update owners set last_name = 'a'                 | chk_owner_last_name_length
            update owners set street = ''                     | chk_owner_street_length
            update owners set city = ''                       | chk_owner_city_length
            update owners set telephone = '1'                 | chk_owner_telephone_length
            update pets set name = ''                         | chk_pet_name_length
            update pets set birth_date = CURRENT_DATE + 2     | chk_pet_birth_date_not_future
            update visits set description = ''                | chk_visit_description_length
            """)
    void schemaChecksAreKnownToPolicy(String sql, String constraint) {
        var details = violate(sql);

        assertThat(details.constraint()).isEqualTo(constraint);
        assertThat(IntegrityPolicy.reason(details.sqlState(), details.constraint(), details.column()))
                .isEqualTo("validation_schema_mismatch");
    }

    @ParameterizedTest(name = "{1}")
    @CsvSource(delimiter = '|', textBlock = """
            update pets set type = 'Dragon'  | fk_pet_type
            update visits set vet_id = 999   | fk_visit_vet
            """)
    void clientForeignKeysAreKnownToPolicy(String sql, String constraint) {
        var details = violate(sql);

        assertThat(details.constraint()).isEqualTo(constraint);
        assertThat(IntegrityPolicy.isClientForeignKey(details.sqlState(), details.constraint())).isTrue();
    }

    @Test
    void unknownVetIs422() throws Exception {
        send(post(VISITS), """
                {"vetId": 999, "startsAt": "2099-01-01T10:00", "description": "checkup"}
                """)
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Referenced resource does not exist"));
    }

    // One supplementary-plane letter: two chars for @Size, one for PostgreSQL length().
    @Test
    void validationSchemaMismatchIs500WithoutLeaks(CapturedOutput output) throws Exception {
        send(put("/api/1/owners/{ownerId}", OWNER), """
                {"firstName": "\\uD840\\uDC0B", "lastName": "Doe", "street": "Main St. 1",
                 "city": "Madison", "telephone": "0000000001"}
                """)
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Internal error"));

        assertThat(output)
                .contains("reason=validation_schema_mismatch")
                .contains("constraint=chk_owner_first_name_length")
                .doesNotContain("Failing row contains");
    }

    @Test
    void duplicateTellsUserWhatIsTaken(CapturedOutput output) throws Exception {
        var visit = """
            {"vetId": %d, "startsAt": "2099-01-01T10:00", "description": "checkup"}
            """;
        send(post(VISITS), visit.formatted(1)).andExpect(status().isCreated());

        // Another vet, so only uq_visit_pet_slot can fire.
        send(post(VISITS), visit.formatted(2))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Pet visit time already exists"));

        assertThat(output)
                .contains("event=duplicate_key")
                .contains("constraint=uq_visit_pet_slot");
    }

    @Test
    void vetCannotBeDoubleBooked() throws Exception {
        var visit = """
            {"vetId": 1, "startsAt": "2099-01-01T11:00", "description": "checkup"}
            """;
        send(post(VISITS), visit).andExpect(status().isCreated());

        // Pet 2 belongs to another owner, so only uq_visit_vet_slot can fire.
        mvc.perform(post("/api/1/owners/{ownerId}/pets/2/visits", OTHER)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(visit))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Vet time slot already exists"));
    }

    private ErrorDetailsExtractor.Details violate(String sql) {
        var e = assertThrows(DataIntegrityViolationException.class, () -> jdbc.sql(sql).update());
        return ErrorDetailsExtractor.extract(e);
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
        return mvc.perform(request
                .with(jwt().jwt(j -> j.subject(OWNER))
                        .authorities(new SimpleGrantedAuthority("ROLE_USER")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}