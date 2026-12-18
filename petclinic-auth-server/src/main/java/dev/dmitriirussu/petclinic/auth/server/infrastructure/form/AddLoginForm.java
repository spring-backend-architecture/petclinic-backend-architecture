package dev.dmitriirussu.petclinic.auth.server.infrastructure.form;

import dev.dmitriirussu.petclinic.auth.server.infrastructure.support.Logins;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record AddLoginForm(

        @NotNull
        @Pattern(
                regexp = Logins.PHONE_REGEX,
                message = "{validation.phone.pattern}"
        )
        String login
) {}
