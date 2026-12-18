package dev.dmitriirussu.petclinic.client.infrastructure.view.ownergraph;

public record OwnerEditView(
        String firstName,
        String lastName,
        String street,
        String city,
        String telephone
) {}
