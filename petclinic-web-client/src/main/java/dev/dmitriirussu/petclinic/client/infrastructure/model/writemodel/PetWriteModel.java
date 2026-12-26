package dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel;

import java.time.LocalDate;

import dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel.validation.ValidationPatterns;
import jakarta.validation.constraints.*;

public record PetWriteModel(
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
        public PetWriteModel {
                name = name == null ? null : name.strip();
                type = type == null ? null : type.strip();
        }
}