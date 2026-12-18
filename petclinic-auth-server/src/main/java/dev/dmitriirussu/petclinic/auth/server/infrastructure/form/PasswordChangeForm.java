package dev.dmitriirussu.petclinic.auth.server.infrastructure.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordChangeForm(

        @NotBlank
        String oldPassword,

        @NotBlank
        @Size(min = 8, max = 72)
        String newPassword,

        @NotBlank
        String confirmPassword
) {}