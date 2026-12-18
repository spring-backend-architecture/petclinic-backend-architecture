package dev.dmitriirussu.petclinic.client.infrastructure.view.ownergraph;

import java.util.List;
import java.util.UUID;

public record OwnerListView(
        UUID id,
        String firstName,
        String lastName,
        String street,
        String city,
        String telephone,
        List<String> petNames
) {}
