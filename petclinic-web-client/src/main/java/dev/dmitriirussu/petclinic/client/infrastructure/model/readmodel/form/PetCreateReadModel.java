package dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.form;

import java.util.List;

public record PetCreateReadModel(
        String firstName,
        String lastName,
        List<String> types
) {
    public PetCreateReadModel {
        types = List.copyOf(types);
    }
}
