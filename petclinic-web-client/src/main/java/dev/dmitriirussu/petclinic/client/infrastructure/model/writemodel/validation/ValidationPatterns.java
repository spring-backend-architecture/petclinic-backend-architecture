package dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel.validation;

public final class ValidationPatterns {

    public static final String NAME
            = "\\p{L}\\p{M}*+(?:[ '’-]?\\p{L}\\p{M}*+)*+";

    private ValidationPatterns() {
    }
}
