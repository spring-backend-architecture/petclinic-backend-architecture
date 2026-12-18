package dev.dmitriirussu.petclinic.client.infrastructure.view.pet;

import java.time.LocalDate;
import java.util.List;

public record PetEditView(
        String name,
        LocalDate birthDate,
        String type,
        String firstName,
        String lastName,
        List<String> types
) {
    public PetEditView {
        types = List.copyOf(types);
    }
}
