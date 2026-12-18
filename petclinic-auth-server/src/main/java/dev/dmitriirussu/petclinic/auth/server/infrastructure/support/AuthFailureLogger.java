package dev.dmitriirussu.petclinic.auth.server.infrastructure.support;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AuthFailureLogger {

    @EventListener
    void onFailure(AbstractAuthenticationFailureEvent event) {
        log.warn("Sign-in failed: {}", event.getException().getClass().getSimpleName());
    }
}
