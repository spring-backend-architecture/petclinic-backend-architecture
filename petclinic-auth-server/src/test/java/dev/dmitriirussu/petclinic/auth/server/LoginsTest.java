package dev.dmitriirussu.petclinic.auth.server;

import dev.dmitriirussu.petclinic.auth.server.infrastructure.support.Logins;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class LoginsTest {

    @Test
    void normalizeStripsAndLowerCases() {
        assertThat(Logins.normalize("  ABC  ")).isEqualTo("abc");
        assertThat(Logins.normalize(null)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"0123456789", "01234567890"})
    void acceptsPhone(String phone) {
        assertThat(phone).matches(Logins.PHONE_REGEX);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "123456789", "123456789012", "12345abcde", "+1234567890"})
    void rejectsNotPhone(String phone) {
        assertThat(phone).doesNotMatch(Logins.PHONE_REGEX);
    }
}
