package dev.dmitriirussu.petclinic.client.infrastructure.view.vet;

public record VetView(
        Integer id,
        String firstName,
        String lastName,
        String specialty
) {}
