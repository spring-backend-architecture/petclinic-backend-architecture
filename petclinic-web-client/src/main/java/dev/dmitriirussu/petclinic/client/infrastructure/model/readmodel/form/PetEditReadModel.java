package dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.form;

import java.time.LocalDate;
import java.util.List;

public record PetEditReadModel(
        String name,
        LocalDate birthDate,
        String type,
        String firstName,
        String lastName,
        List<String> types
) {
    public PetEditReadModel {
        types = List.copyOf(types);
    }
}
