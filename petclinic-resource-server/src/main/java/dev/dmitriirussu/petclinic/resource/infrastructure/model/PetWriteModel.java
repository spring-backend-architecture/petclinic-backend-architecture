package dev.dmitriirussu.petclinic.resource.infrastructure.model;

import java.time.LocalDate;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;

public record PetWriteModel(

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
        public PetWriteModel withOwnerId(UUID ownerId) {
                return new PetWriteModel(id, ownerId, name, birthDate, type);
        }

        public PetWriteModel withPetIdAndOwnerId(Integer id, UUID ownerId) {
                return new PetWriteModel(id, ownerId, name, birthDate, type);
        }
}