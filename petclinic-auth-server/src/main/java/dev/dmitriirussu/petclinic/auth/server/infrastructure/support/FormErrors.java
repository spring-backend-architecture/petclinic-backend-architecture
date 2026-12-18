package dev.dmitriirussu.petclinic.auth.server.infrastructure.support;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class FormErrors {

    private final MessageSource messages;

    public Map<String, String> of(BindingResult br) {
        return br.getFieldErrors().stream().collect(
                Collectors.toMap(
                        FieldError::getField,
                        e -> messages.getMessage(e, LocaleContextHolder.getLocale()),
                        (a, b) -> a)
        );
    }
}
