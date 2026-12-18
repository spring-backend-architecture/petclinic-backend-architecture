package dev.dmitriirussu.petclinic.client.infrastructure.view.ownergraph;

import java.time.LocalDateTime;

public record VisitView(
        Integer id,
        LocalDateTime startsAt,
        String description,
        String vetFirstName,
        String vetLastName
) {}