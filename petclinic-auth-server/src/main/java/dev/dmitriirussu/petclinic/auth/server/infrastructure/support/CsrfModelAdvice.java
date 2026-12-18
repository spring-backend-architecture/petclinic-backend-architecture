package dev.dmitriirussu.petclinic.auth.server.infrastructure.support;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class CsrfModelAdvice {

    @ModelAttribute("csrf")
    public CsrfToken csrf(CsrfToken token) {
        return token;
    }
}
