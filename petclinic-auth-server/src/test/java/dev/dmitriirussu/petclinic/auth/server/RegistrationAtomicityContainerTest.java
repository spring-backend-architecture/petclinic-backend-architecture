package dev.dmitriirussu.petclinic.auth.server;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
class RegistrationAtomicityContainerTest { // deliberately NOT @Transactional: real commits and rollbacks

    private static final String PHONE = "5550000001";

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:19");

    @Autowired
    MockMvc mvc;
    @Autowired
    JdbcClient jdbc;

    @AfterEach
    void cleanUp() {
        // logins and authorities go away through ON DELETE CASCADE
        jdbc.sql("delete from users where username in (select user_id from logins where login = :login)")
                .param("login", PHONE)
                .update();
    }

    @Test
    void a_failed_registration_leaves_no_account_behind() throws Exception {
        int usersBefore = count("select count(*) from users");

        mvc.perform(post("/register").with(csrf())
                        .param("phone", PHONE)
                        .param("password", "p1")
                        .param("confirmPassword", "p1"))
                .andExpect(redirectedUrl("/login"));

        // Same phone again: the users row is written first, then the logins insert fails,
        // so the whole account write has to roll back.
        mvc.perform(post("/register").with(csrf())
                        .param("phone", PHONE)
                        .param("password", "p2")
                        .param("confirmPassword", "p2"))
                .andExpect(content().string(containsString("This phone is already registered")));

        assertThat(count("select count(*) from users")).isEqualTo(usersBefore + 1);
        // Invariant: every account has at least one login.
        assertThat(count("""
                select count(*) from users u
                where not exists (select 1 from logins l where l.user_id = u.username)
                """)).isZero();
    }

    private int count(String sql) {
        return jdbc.sql(sql).query(Integer.class).single();
    }
}