package dev.dmitriirussu.petclinic.client.presentation.support;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
class ViewModelAdvice {

    @ModelAttribute("admin")
    boolean admin(Authentication authentication) {
        return authentication != null
                && authentication.getAuthorities().contains(
                new SimpleGrantedAuthority("ROLE_ADMIN")
        );
    }

    @ModelAttribute("csrf")
    CsrfToken csrf(CsrfToken token) {
        return token;
    }
}