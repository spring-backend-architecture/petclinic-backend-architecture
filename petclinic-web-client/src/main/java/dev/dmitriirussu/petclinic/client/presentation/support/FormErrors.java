package dev.dmitriirussu.petclinic.client.presentation.support;

import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.Map;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FormErrors {

    private final MessageSource messages; // CHANGED

    public Map<String, String> of(BindingResult br) { // CHANGED: not static
        return br.getFieldErrors().stream().collect(
                Collectors.toMap(
                        FieldError::getField,
                        e -> messages.getMessage(e, LocaleContextHolder.getLocale()), // CHANGED
                        (a, b) -> a));
    }
}