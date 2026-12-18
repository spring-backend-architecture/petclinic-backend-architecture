package dev.dmitriirussu.petclinic.client.presentation.request;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.UUID;

public record VisitRequest(
        @NotNull(message = "{vet.required}")
        Integer vetId,

        @NotNull(message = "{startsAt.required}")
        @Future(message = "{startsAt.future}")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime startsAt,

        @NotBlank(message = "{description.required}")
        @Size(max = 255, message = "{description.size}")
        String description
) {
        public VisitRequest {
                description = description == null ? null : description.strip();
        }
}