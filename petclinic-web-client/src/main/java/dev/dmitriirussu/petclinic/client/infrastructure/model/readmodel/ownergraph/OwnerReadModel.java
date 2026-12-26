package dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.ownergraph;

import java.util.List;
import java.util.UUID;

public record OwnerReadModel(
        UUID id,
        String firstName,
        String lastName,
        String street,
        String city,
        String telephone,
        List<PetReadModel> pets
) {}
