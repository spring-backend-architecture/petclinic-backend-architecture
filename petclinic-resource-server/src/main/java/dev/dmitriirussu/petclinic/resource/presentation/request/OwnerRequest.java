package dev.dmitriirussu.petclinic.resource.presentation.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record OwnerRequest(
        @JsonIgnore
        //@Schema(hidden = true) - Скрыть из OpenAPI (если springdoc)
        UUID id,

        @NotBlank
        @Size(min = 2, max = 50)
        @Pattern(regexp = "[\\p{L}\\p{M}\\- ]+")
        String firstName,

        @NotBlank
        @Size(min = 2, max = 50)
        @Pattern(regexp = "[\\p{L}\\p{M}\\- ]+")
        String lastName,

        @NotBlank
        @Size(min = 1, max = 100)
        String street,

        @NotBlank
        @Size(min = 1, max = 50)
        String city,

        @NotBlank
        @Size(min = 10, max = 11)
        @Pattern(regexp = "\\+?[0-9 ()-]+")
        String telephone
) {
        public OwnerRequest withId(UUID id) {
                return new OwnerRequest(id, firstName, lastName, street, city, telephone);
        }
}