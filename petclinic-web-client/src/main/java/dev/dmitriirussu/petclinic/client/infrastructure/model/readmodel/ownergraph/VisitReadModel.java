package dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.ownergraph;

import java.time.LocalDateTime;

public record VisitReadModel(
        Integer id,
        LocalDateTime startsAt,
        String description,
        String vetFirstName,
        String vetLastName
) {}