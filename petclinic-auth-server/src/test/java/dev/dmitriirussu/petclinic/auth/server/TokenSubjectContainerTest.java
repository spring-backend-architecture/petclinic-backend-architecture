package dev.dmitriirussu.petclinic.auth.server;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
class TokenSubjectContainerTest {

    private static final String ACCOUNT_A = "00000000-0000-0000-0000-000000000001";
    private static final String ACCOUNT_B = "00000000-0000-0000-0000-000000000003";
    private static final String CLIENT_ID = "client";
    private static final String CLIENT_SECRET = "secret";
    // Must match the registered client in the seed migration.
    private static final String REDIRECT_URI = "http://localhost:8080/login/oauth2/code/login-client";

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:19");

    @Autowired
    MockMvc mvc;
    @Autowired
    JdbcClient jdbc;
    @Autowired
    JwtDecoder jwtDecoder;

    @Test
    void every_login_gives_tokens_whose_subject_is_the_account_key() throws Exception {
        Tokens viaA = tokens(signIn("0000000001", "1"));
        Tokens viaAlt = tokens(signIn("0000000012", "1"));
        Tokens viaB = tokens(signIn("0000000003", "3"));

        assertThat(subject(viaA.accessToken())).isEqualTo(ACCOUNT_A);
        assertThat(subject(viaA.idToken())).isEqualTo(ACCOUNT_A);
        assertThat(subject(viaAlt.accessToken())).isEqualTo(ACCOUNT_A);
        assertThat(subject(viaAlt.idToken())).isEqualTo(ACCOUNT_A);
        assertThat(subject(viaB.accessToken())).isEqualTo(ACCOUNT_B);
        assertThat(subject(viaB.idToken())).isEqualTo(ACCOUNT_B);

        // The default oauth2_authorization table stores account keys, never logins.
        List<String> principals = jdbc.sql("select distinct principal_name from oauth2_authorization")
                .query(String.class)
                .list();
        assertThat(principals).containsExactlyInAnyOrder(ACCOUNT_A, ACCOUNT_B);
    }

    @Test
    void userinfo_accepts_the_token_and_resolves_the_account_key() throws Exception {
        Tokens tokens = tokens(signIn("0000000012", "1"));

        mvc.perform(get("/userinfo").header("Authorization", "Bearer " + tokens.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sub").value(ACCOUNT_A));
    }

    @Test
    void userinfo_rejects_requests_without_a_token() throws Exception {
        // JSON request should receive 401 rather than a browser login redirect.
        mvc.perform(get("/userinfo").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void subject_survives_changes_of_the_login_set() throws Exception {
        MockHttpSession session = signIn("0000000001", "1");
        String before = subject(tokens(session).accessToken());

        mvc.perform(post("/logins/add").session(session).with(csrf())
                        .param("login", "0000000013"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(post("/logins/delete").session(session).with(csrf())
                        .param("login", "0000000001"))
                .andExpect(status().is3xxRedirection());

        String after = subject(tokens(signIn("0000000013", "1")).accessToken());
        assertThat(before).isEqualTo(ACCOUNT_A);
        assertThat(after).isEqualTo(before);

        int remaining = jdbc.sql("select count(*) from logins where login = :login")
                .param("login", "0000000001")
                .query(Integer.class)
                .single();
        assertThat(remaining).isZero();
    }

    private record Tokens(String accessToken, String idToken) {}

    private MockHttpSession signIn(String login, String password) throws Exception {
        MvcResult result = mvc.perform(formLogin().user(login).password(password))
                .andExpect(authenticated())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    // Full authorization_code flow: obtain code, exchange it.
    private Tokens tokens(MockHttpSession session) throws Exception {
        String location = mvc.perform(get("/oauth2/authorize")
                        .session(session)
                        .queryParam("response_type", "code")
                        .queryParam("client_id", CLIENT_ID)
                        .queryParam("scope", "openid")
                        .queryParam("redirect_uri", REDIRECT_URI)
                        .queryParam("state", "test-state")
                        .queryParam("nonce", "test-nonce"))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();
        assertThat(location).isNotBlank();

        String code = UriComponentsBuilder.fromUriString(location).build()
                .getQueryParams().getFirst("code");
        assertThat(code).isNotBlank();

        String body = mvc.perform(post("/oauth2/token")
                        .with(httpBasic(CLIENT_ID, CLIENT_SECRET))
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("grant_type", "authorization_code")
                        .param("code", code)
                        .param("redirect_uri", REDIRECT_URI))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String accessToken = JsonPath.read(body, "$.access_token");
        String idToken = JsonPath.read(body, "$.id_token");
        return new Tokens(accessToken, idToken);
    }

    private String subject(String jwt) {
        return jwtDecoder.decode(jwt).getSubject();
    }
}