package dev.dmitriirussu.petclinic.resource.presentation.request;

import java.time.LocalDate;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;

public record PetRequest(

        @JsonIgnore
        Integer id,

        @JsonIgnore
        UUID ownerId,

        @NotBlank
        @Size(min = 1, max = 30)
        @Pattern(regexp = "[\\p{L}\\p{M}\\- ]+")
        String name,

        @NotNull
        @PastOrPresent
        LocalDate birthDate,

        @NotBlank
        String type
) {
        public PetRequest withOwnerId(UUID ownerId) {
                return new PetRequest(id, ownerId, name, birthDate, type);
        }

        public PetRequest withPetIdAndOwnerId(Integer id, UUID ownerId) {
                return new PetRequest(id, ownerId, name, birthDate, type);
        }
}