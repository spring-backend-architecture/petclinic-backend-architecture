package dev.dmitriirussu.petclinic.auth.server.infrastructure.support;

import java.util.Locale;

public final class Logins {

    public static final String PHONE_REGEX = "[0-9]{10,11}";

    private Logins() {}

    /*Locale.ROOT is essential: with a Turkish default locale "I".toLowerCase()
    gives a dotless "ı", and "INFO@x.com" would not match "info@x.com".*/
    public static String normalize(String raw) {
        return raw == null ? "" : raw.strip().toLowerCase(Locale.ROOT);
    }
}