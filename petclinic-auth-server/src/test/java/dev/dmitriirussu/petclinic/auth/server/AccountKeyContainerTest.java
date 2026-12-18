package dev.dmitriirussu.petclinic.auth.server;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.UUID;

import static org.hamcrest.Matchers.not;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.hamcrest.Matchers.hasKey;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Testcontainers(disabledWithoutDocker = true)
class AccountKeyContainerTest {

    // Seed data: account A has two phone numbers, account B has one.
    private static final String ACCOUNT_A = "00000000-0000-0000-0000-000000000001";
    private static final String ACCOUNT_B = "00000000-0000-0000-0000-000000000003";

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:19");

    @Autowired
    MockMvc mvc;
    @Autowired
    JdbcClient jdbc;

    @Test
    void registration_creates_account_keyed_by_uuid_in_standard_tables() throws Exception {
        String phone = "5550000002";

        mvc.perform(post("/register").with(csrf())
                        .param("phone", phone)
                        .param("password", "p1")
                        .param("confirmPassword", "p1"))
                .andExpect(redirectedUrl("/login"));

        String userId = jdbc.sql("select user_id from logins where login = :login")
                .param("login", phone)
                .query(String.class)
                .single();
        // The key is a UUID, not the login; the login is stored only in logins.
        assertThat(UUID.fromString(userId).toString()).isEqualTo(userId);
        assertThat(count("select count(*) from users where username = :v", userId)).isEqualTo(1);
        assertThat(count("select count(*) from users where username = :v", phone)).isZero();
        assertThat(count(
                "select count(*) from authorities where username = :v and authority = 'ROLE_USER'",
                userId)).isEqualTo(1);
    }

    @Test
    void every_login_of_an_account_signs_in_as_the_same_account() throws Exception {
        signIn("0000000001", "1").andExpect(authenticated().withUsername(ACCOUNT_A));
        signIn("0000000012", "1").andExpect(authenticated().withUsername(ACCOUNT_A));
        signIn("0000000003", "3").andExpect(authenticated().withUsername(ACCOUNT_B));
    }

    @Test
    void login_lifecycle_never_changes_the_account_key() throws Exception {
        MockHttpSession session = sessionOf("0000000001", "1");

        mvc.perform(post("/logins/add").session(session).with(csrf())
                        .param("login", "0000000013"))
                .andExpect(redirectedUrl("/"));
        signIn("0000000013", "1").andExpect(authenticated().withUsername(ACCOUNT_A));

        mvc.perform(post("/logins/delete").session(session).with(csrf())
                        .param("login", "0000000001"))
                .andExpect(redirectedUrl("/"));
        signIn("0000000001", "1").andExpect(unauthenticated());
        signIn("0000000013", "1").andExpect(authenticated().withUsername(ACCOUNT_A));
    }

    @Test
    void the_last_login_cannot_be_removed() throws Exception {
        MockHttpSession session = sessionOf("0000000003", "3");

        mvc.perform(post("/logins/delete").session(session).with(csrf())
                        .param("login", "0000000003"))
                .andExpect(redirectedUrl("/"));

        signIn("0000000003", "3").andExpect(authenticated().withUsername(ACCOUNT_B));
    }

    @Test
    void password_belongs_to_the_account_not_to_a_login() throws Exception {
        MockHttpSession session = sessionOf("0000000001", "1");

        mvc.perform(post("/password").session(session).with(csrf())
                        .param("oldPassword", "1")
                        .param("newPassword", "new-password-1")
                        .param("confirmPassword", "new-password-1"))
                .andExpect(redirectedUrl("/"));

        String stored = jdbc.sql("select password from users where username = :id")
                .param("id", ACCOUNT_A)
                .query(String.class)
                .single();
        assertThat(stored).startsWith("{bcrypt}");

        signIn("0000000001", "new-password-1").andExpect(authenticated().withUsername(ACCOUNT_A));
        signIn("0000000012", "new-password-1").andExpect(authenticated().withUsername(ACCOUNT_A));
        signIn("0000000001", "1").andExpect(unauthenticated());
    }

    @Test
    void sign_in_page_matches_the_contract_form_login_expects() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("action=\"/login\"")))
                .andExpect(content().string(containsString("name=\"username\"")))
                .andExpect(content().string(containsString("name=\"password\"")))
                .andExpect(content().string(containsString("name=\"_csrf\"")))
                .andExpect(content().string(containsString("href=\"/register\"")));
    }

    @Test
    void profile_page_shows_the_account_key_and_all_its_logins() throws Exception {
        // Account A has two phone numbers: removal is offered.
        mvc.perform(get("/").session(sessionOf("0000000001", "1")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(ACCOUNT_A)))
                .andExpect(content().string(containsString("0000000001")))
                .andExpect(content().string(containsString("0000000012")))
                .andExpect(content().string(containsString("/logins/delete")));

        // Account B has only one phone number: removal is not offered.
        mvc.perform(get("/").session(sessionOf("0000000003", "3")))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("/logins/delete"))));
    }

    @Test
    void invalid_registration_shows_field_errors() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("phone", "abc")
                        .param("password", "")
                        .param("confirmPassword", ""))
                .andExpect(view().name("register"))
                .andExpect(model().attribute("errors", hasKey("phone")))
                .andExpect(model().attribute("errors", hasKey("password")));
    }

    @Test
    void post_without_csrf_is_forbidden() throws Exception {
        mvc.perform(post("/register"))
                .andExpect(status().isForbidden());
    }

    @Test
    void wrong_current_password_is_rejected() throws Exception {
        mvc.perform(post("/password").with(csrf()).with(user(ACCOUNT_B))
                        .param("oldPassword", "wrong")
                        .param("newPassword", "new-password-1")
                        .param("confirmPassword", "new-password-1"))
                .andExpect(model().attribute("error", "Current password is incorrect"));
    }

    @Test
    void taken_login_cannot_be_added() throws Exception {
        mvc.perform(post("/logins/add").with(csrf()).with(user(ACCOUNT_B))
                        .param("login", "0000000001"))
                .andExpect(model().attribute("error", "This login is already taken"));
    }

    @Test
    void foreign_login_cannot_be_removed() throws Exception {
        mvc.perform(post("/logins/delete").with(csrf()).with(user(ACCOUNT_B))
                        .param("login", "0000000001"))
                .andExpect(flash().attribute("error", "Login not found"));
    }

    private ResultActions signIn(String login, String password) throws Exception {
        return mvc.perform(formLogin().user(login).password(password));
    }

    private MockHttpSession sessionOf(String login, String password) throws Exception {
        MvcResult result = signIn(login, password)
                .andExpect(authenticated())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private int count(String sql, String value) {
        return jdbc.sql(sql)
                .param("v", value)
                .query(Integer.class)
                .single();
    }
}