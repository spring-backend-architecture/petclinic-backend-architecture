package dev.dmitriirussu.petclinic.auth.server.infrastructure;

import dev.dmitriirussu.petclinic.auth.server.infrastructure.form.RegistrationForm;
import dev.dmitriirussu.petclinic.auth.server.infrastructure.result.RegistrationResult;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.UUID;

import dev.dmitriirussu.petclinic.auth.server.infrastructure.support.Logins;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final JdbcClient jdbc;
    private final JdbcUserDetailsManager users;
    private final PasswordEncoder passwordEncoder;

    public record Registration(RegistrationResult result, String userId) {}

    @Transactional
    public Registration register(RegistrationForm form) {
        if (!form.password().equals(form.confirmPassword())) {
            return new Registration(RegistrationResult.PASSWORDS_MISMATCH, null);
        }
        String login = Logins.normalize(form.phone());
        // The account key is generated here; the login is stored separately in logins.
        String userId = UUID.randomUUID().toString();

        users.createUser(User.withUsername(userId)
                .password(passwordEncoder.encode(form.password()))
                .authorities("ROLE_USER")
                .build());
        try {
            jdbc.sql("insert into logins (login, user_id) values (:login, :userId)")
                    .param("login", login)
                    .param("userId", userId)
                    .update();
            return new Registration(RegistrationResult.OK, userId);
        } catch (DuplicateKeyException e) {
            /*The exception is swallowed, so the rollback of the already inserted
            users/authorities rows has to be requested manually.*/
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return new Registration(RegistrationResult.PHONE_TAKEN, null);
        }
    }
}