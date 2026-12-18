package dev.dmitriirussu.petclinic.resource.presentation.request;

import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;

public record VisitRequest(

        @JsonIgnore
        Integer petId,

        @JsonIgnore
        UUID ownerId,

        @NotNull
        Integer vetId,

        @NotNull
        @Future
        LocalDateTime startsAt,

        @NotBlank
        @Size(min = 1, max = 255)
        String description
) {
        @JsonIgnore
        @AssertTrue(message = "Not a bookable slot")
        public boolean isBookableSlot() {
                return startsAt == null || startsAt.toString().matches(".*T(09|1[0-6]):[03]0");
        }

        public VisitRequest withPetIdAndOwnerId(Integer petId, UUID ownerId) {
                return new VisitRequest(
                        petId, ownerId, vetId, startsAt, description
                );
        }
}