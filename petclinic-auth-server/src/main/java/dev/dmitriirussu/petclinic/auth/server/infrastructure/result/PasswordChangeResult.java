package dev.dmitriirussu.petclinic.auth.server.infrastructure.result;

public enum PasswordChangeResult {
    OK,
    WRONG_OLD_PASSWORD,
    PASSWORDS_MISMATCH
}