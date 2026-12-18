package dev.dmitriirussu.petclinic.client.infrastructure.view.visit;

import dev.dmitriirussu.petclinic.client.infrastructure.view.ownergraph.VisitView;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record VisitCreateView(
        Integer petId,
        String petName,
        LocalDate birthDate,
        String type,
        UUID ownerId,
        String ownerFirstName,
        String ownerLastName,
        List<VisitView> visits
) {
    public VisitCreateView {
        visits = List.copyOf(visits);
    }
}
