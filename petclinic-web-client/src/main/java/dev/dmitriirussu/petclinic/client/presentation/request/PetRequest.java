package dev.dmitriirussu.petclinic.client.presentation.request;

import java.time.LocalDate;

import jakarta.validation.constraints.*;

public record PetRequest(
        @NotBlank(message = "{name.required}")
        @Size(max = 30, message = "{petName.size}")
        @Pattern(regexp = ValidationPatterns.NAME, message = "{name.pattern}")
        String name,

        @NotNull(message = "{birthDate.required}")
        @PastOrPresent(message = "{birthDate.pastOrPresent}")
        LocalDate birthDate,

        @NotBlank(message = "{type.required}")
        String type
) {
        public PetRequest {
                name = name == null ? null : name.strip();
                type = type == null ? null : type.strip();
        }
}