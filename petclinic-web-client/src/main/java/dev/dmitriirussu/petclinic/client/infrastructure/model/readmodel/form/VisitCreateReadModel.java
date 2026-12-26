package dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.form;

import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.ownergraph.VisitReadModel;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record VisitCreateReadModel(
        Integer petId,
        String petName,
        LocalDate birthDate,
        String type,
        UUID ownerId,
        String ownerFirstName,
        String ownerLastName,
        List<VisitReadModel> visits
) {
    public VisitCreateReadModel {
        visits = List.copyOf(visits);
    }
}
