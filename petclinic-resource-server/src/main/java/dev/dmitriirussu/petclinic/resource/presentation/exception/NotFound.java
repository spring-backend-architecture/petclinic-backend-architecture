package dev.dmitriirussu.petclinic.resource.presentation.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class NotFound {

    private NotFound() {}

    public static ResponseStatusException notFound() {
        return new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Resource not found."
        );
    }

    public static void requireFound(boolean found) {
        if (!found) throw notFound();
    }
}