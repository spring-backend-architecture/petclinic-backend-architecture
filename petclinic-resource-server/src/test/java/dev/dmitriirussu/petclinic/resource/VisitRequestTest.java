package dev.dmitriirussu.petclinic.resource;

import dev.dmitriirussu.petclinic.resource.infrastructure.model.VisitWriteModel;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VisitRequestTest {

    private final Validator validator
            = Validation.buildDefaultValidatorFactory().getValidator();

    @ParameterizedTest
    @CsvSource({
            "2099-01-01T09:00,    true",
            "2099-01-01T16:30,    true",
            "2099-01-01T08:30,    false",
            "2099-01-01T17:00,    false",
            "2099-01-01T10:17,    false",
            "2099-01-01T10:00:05, false"
    })
    void acceptsOnlyBookableSlots(LocalDateTime startsAt, boolean valid) {
        var request = new VisitWriteModel(1, null, 1, startsAt, "checkup");

        assertEquals(valid, validator.validate(request).isEmpty());
    }
}
