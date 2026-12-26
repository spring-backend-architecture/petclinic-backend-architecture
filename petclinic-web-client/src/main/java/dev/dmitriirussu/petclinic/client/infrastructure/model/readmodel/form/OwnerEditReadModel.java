package dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.form;

public record OwnerEditReadModel(
        String firstName,
        String lastName,
        String street,
        String city,
        String telephone
) {}
