package dev.dmitriirussu.petclinic.client.infrastructure.view.ownergraph;

import java.time.LocalDate;
import java.util.List;

public record PetView(
        Integer id,
        String name,
        LocalDate birthDate,
        String type,
        List<VisitView> visits
) {}
