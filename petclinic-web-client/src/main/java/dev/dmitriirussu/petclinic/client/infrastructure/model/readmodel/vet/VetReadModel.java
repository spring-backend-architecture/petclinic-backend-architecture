package dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.vet;

public record VetReadModel(
        Integer id,
        String firstName,
        String lastName,
        String specialty
) {}
