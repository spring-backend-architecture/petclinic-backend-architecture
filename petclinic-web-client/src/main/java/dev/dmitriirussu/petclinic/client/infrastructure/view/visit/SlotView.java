package dev.dmitriirussu.petclinic.client.infrastructure.view.visit;

import java.time.LocalDateTime;

public record SlotView(LocalDateTime startsAt, boolean free) {}
