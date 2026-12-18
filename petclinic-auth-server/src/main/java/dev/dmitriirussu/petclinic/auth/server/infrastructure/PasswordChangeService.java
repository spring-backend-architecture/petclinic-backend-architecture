package dev.dmitriirussu.petclinic.auth.server.infrastructure;

import dev.dmitriirussu.petclinic.auth.server.infrastructure.form.PasswordChangeForm;
import dev.dmitriirussu.petclinic.auth.server.infrastructure.result.PasswordChangeResult;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class PasswordChangeService {

    private final JdbcUserDetailsManager users;
    private final PasswordEncoder passwordEncoder;

    public PasswordChangeResult change(PasswordChangeForm form) {
        if (!form.newPassword().equals(form.confirmPassword())) {
            return PasswordChangeResult.PASSWORDS_MISMATCH;
        }
        try {
            /*Standard flow: the manager takes the account (UUID) from the SecurityContext
            and re-checks the old password through its own AuthenticationManager
            (see SecurityConfig). It does not encode, so the new hash is built here.*/
            users.changePassword(
                    form.oldPassword(),
                    Objects.requireNonNull(passwordEncoder.encode(form.newPassword()))
            );
            return PasswordChangeResult.OK;
        } catch (BadCredentialsException e) {
            return PasswordChangeResult.WRONG_OLD_PASSWORD;
        }
    }
}