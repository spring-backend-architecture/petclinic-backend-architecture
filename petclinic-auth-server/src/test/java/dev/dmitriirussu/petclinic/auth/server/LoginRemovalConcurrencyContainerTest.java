package dev.dmitriirussu.petclinic.auth.server;

import dev.dmitriirussu.petclinic.auth.server.infrastructure.AccountLoginsService;
import dev.dmitriirussu.petclinic.auth.server.infrastructure.result.RemoveLoginResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;


import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class LoginRemovalConcurrencyContainerTest { // deliberately NOT @Transactional: needs real commits and two connections

    private static final String ACCOUNT = "00000000-0000-0000-0000-000000000099";
    private static final String FIRST = "5550000003";
    private static final String SECOND = "5550000004";

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:19");

    @Autowired
    AccountLoginsService service;
    @Autowired
    JdbcClient jdbc;
    @Autowired
    PlatformTransactionManager transactionManager;

    @BeforeEach
    void createAccountWithTwoLogins() {
        jdbc.sql("insert into users (username, password, enabled) values (:id, '{noop}x', true)")
                .param("id", ACCOUNT)
                .update();
        jdbc.sql("insert into logins (login, user_id) values (:first, :id), (:second, :id)")
                .param("first", FIRST)
                .param("second", SECOND)
                .param("id", ACCOUNT)
                .update();
    }

    @AfterEach
    void cleanUp() {
        // logins go away through ON DELETE CASCADE
        jdbc.sql("delete from users where username = :id").param("id", ACCOUNT).update();
    }

    @Test
    void concurrent_removals_cannot_leave_the_account_without_logins() throws Exception {
        var transaction = new TransactionTemplate(transactionManager);
        var firstHoldsLock = new CountDownLatch(1);
        var releaseFirst = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            // Transaction 1 removes the first login and stays open, keeping the account row locked.
            Future<RemoveLoginResult> first = pool.submit(() -> transaction.execute(status -> {
                RemoveLoginResult result = service.remove(ACCOUNT, FIRST);
                firstHoldsLock.countDown();
                await(releaseFirst);
                return result;
            }));
            assertThat(firstHoldsLock.await(10, SECONDS)).isTrue();

            // Without the account lock transaction 2 would see two logins and finish at once.
            Future<RemoveLoginResult> second = pool.submit(() -> service.remove(ACCOUNT, SECOND));
            Thread.sleep(500);
            assertThat(second.isDone())
                    .as("the second removal must wait for the account lock")
                    .isFalse();

            releaseFirst.countDown();
            assertThat(first.get(10, SECONDS)).isEqualTo(RemoveLoginResult.OK);
            assertThat(second.get(10, SECONDS)).isEqualTo(RemoveLoginResult.LAST_LOGIN);

            int left = jdbc.sql("select count(*) from logins where user_id = :id")
                    .param("id", ACCOUNT)
                    .query(Integer.class)
                    .single();
            assertThat(left).isEqualTo(1);
        } finally {
            releaseFirst.countDown();
            pool.shutdownNow();
        }
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await(10, SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}