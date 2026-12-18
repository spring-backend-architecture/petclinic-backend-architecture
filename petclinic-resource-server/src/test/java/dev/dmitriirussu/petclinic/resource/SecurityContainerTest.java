package dev.dmitriirussu.petclinic.resource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class SecurityContainerTest {

    private static final String OWNER = "00000000-0000-0000-0000-000000000001";
    private static final String OTHER = "00000000-0000-0000-0000-000000000002";

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:19");


    @Autowired MockMvc mvc;
    @MockitoBean JwtDecoder decoder;

    @BeforeEach
    void tokens() {
        when(decoder.decode("user")).thenReturn(token("USER"));
        when(decoder.decode("admin")).thenReturn(token("ADMIN"));
        when(decoder.decode("bad")).thenThrow(new BadJwtException("bad"));
    }

    @Test
    void healthIsPublic() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void infoRequiresToken() throws Exception {
        mvc.perform(get("/actuator/info"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userRoleComesFromRolesClaim() throws Exception {
        perform("/owners/" + OWNER, "user").andExpect(status().isOk());
    }

    @Test
    void noTokenIs401() throws Exception {
        mvc.perform(get("/api/1/owners/{ownerId}", OWNER))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("unauthorized"));
    }

    @Test
    void invalidTokenIs401() throws Exception {
        perform("/owners/" + OWNER, "bad").andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/owners/search",
            "/owners/" + OTHER,
            "/owners/" + OTHER + "/edit",
            "/owners/" + OTHER + "/pets/new",
            "/owners/" + OTHER + "/pets/2/edit",
            "/owners/" + OTHER + "/pets/2/visits/new"
    })
    void userCannotAccessForeignData(String path) throws Exception {
        perform(path, "user")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("forbidden"));
    }

    // Pet 2 belongs to OTHER: 404 here would mean the owner id came from the token
    @ParameterizedTest
    @ValueSource(strings = {
            "/owners/search",
            "/owners/" + OTHER,
            "/owners/" + OTHER + "/pets/2/edit"
    })
    void adminRoleComesFromRolesClaim(String path) throws Exception {
        perform(path, "admin").andExpect(status().isOk());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
        POST | /owners/00000000-0000-0000-0000-000000000002/pets          | {"name": "Rex", "birthDate": "2020-01-01", "type": "Dog"}
        PUT  | /owners/00000000-0000-0000-0000-000000000002/pets/2        | {"name": "Rex", "birthDate": "2020-01-01", "type": "Dog"}
        PUT  | /owners/00000000-0000-0000-0000-000000000002               | {"firstName": "John", "lastName": "Doe", "street": "Main St. 1", "city": "Madison", "telephone": "0000000099"}
        POST | /owners/00000000-0000-0000-0000-000000000002/pets/2/visits | {"vetId": 1, "startsAt": "2099-01-01T10:00", "description": "checkup"}
        """)
    void userCannotWriteForeignData(String method, String path, String body) throws Exception {
        mvc.perform(request(HttpMethod.valueOf(method), "/api/1" + path)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void malformedOwnerIdIs400() throws Exception {
        perform("/owners/abc", "admin").andExpect(status().isBadRequest());
    }

    private ResultActions perform(String path, String token) throws Exception {
        return mvc.perform(get("/api/1" + path)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    private static Jwt token(String role) {
        return Jwt.withTokenValue("t")
                .header("alg", "none")
                .subject(OWNER)
                .claim("roles", List.of(role))
                .build();
    }
}