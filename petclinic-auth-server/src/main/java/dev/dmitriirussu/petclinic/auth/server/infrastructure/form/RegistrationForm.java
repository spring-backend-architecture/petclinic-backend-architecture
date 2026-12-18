package dev.dmitriirussu.petclinic.auth.server.infrastructure.form;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import dev.dmitriirussu.petclinic.auth.server.infrastructure.support.Logins;

public record RegistrationForm(

        @NotNull
        @Pattern(
                regexp = Logins.PHONE_REGEX,
                message = "{validation.phone.pattern}"
        )
        String phone,

        @NotNull
        @Size(min = 1, max = 2) // demo
        String password,

        @NotNull
        @Size(min = 1, max = 2) // demo
        String confirmPassword
) {}