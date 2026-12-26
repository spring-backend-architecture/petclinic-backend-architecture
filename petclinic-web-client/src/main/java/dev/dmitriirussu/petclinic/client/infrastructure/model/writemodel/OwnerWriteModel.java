package dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel;

import dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel.validation.ValidationPatterns;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record OwnerWriteModel(
        @NotBlank(message = "{name.required}")
        @Size(min = 2, max = 50, message = "{name.size}")
        @Pattern(regexp = ValidationPatterns.NAME, message = "{name.pattern}")
        String firstName,

        @NotBlank(message = "{name.required}")
        @Size(min = 2, max = 50, message = "{name.size}")
        @Pattern(regexp = ValidationPatterns.NAME, message = "{name.pattern}")
        String lastName,

        @NotBlank(message = "{street.required}")
        @Size(min = 2, max = 100, message = "{street.size}")
        String street,

        @NotBlank(message = "{city.required}")
        @Size(min = 2, max = 50, message = "{city.size}")
        String city,

        @NotBlank(message = "{telephone.required}")
        @Pattern(regexp = "\\d{10,11}", message = "{telephone.pattern}")
        String telephone
) {
        public OwnerWriteModel {
                firstName = strip(firstName);
                lastName = strip(lastName);
                street = strip(street);
                city = strip(city);
                telephone = strip(telephone);
        }

        private static String strip(String value) {
                return value == null ? null : value.strip();
        }
}