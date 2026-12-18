package dev.dmitriirussu.petclinic.client.infrastructure.view.pet;

import java.util.List;

public record PetCreateView(
        String firstName,
        String lastName,
        List<String> types
) {
    public PetCreateView {
        types = List.copyOf(types);
    }
}
