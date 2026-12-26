package dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.ownergraph;

import java.time.LocalDate;
import java.util.List;

public record PetReadModel(
        Integer id,
        String name,
        LocalDate birthDate,
        String type,
        List<VisitReadModel> visits
) {}
