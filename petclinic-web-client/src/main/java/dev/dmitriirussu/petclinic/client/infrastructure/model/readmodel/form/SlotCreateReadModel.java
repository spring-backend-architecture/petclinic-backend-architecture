package dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.form;

import java.time.LocalDateTime;

public record SlotCreateReadModel(LocalDateTime startsAt, boolean free) {}
