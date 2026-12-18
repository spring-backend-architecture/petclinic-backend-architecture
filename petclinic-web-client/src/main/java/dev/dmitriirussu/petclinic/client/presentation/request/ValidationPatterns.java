package dev.dmitriirussu.petclinic.client.presentation.request;

public final class ValidationPatterns {

    public static final String NAME
            = "\\p{L}\\p{M}*+(?:[ '’-]?\\p{L}\\p{M}*+)*+";

    private ValidationPatterns() {
    }
}
