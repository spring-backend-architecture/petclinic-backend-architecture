package dev.dmitriirussu.petclinic.client.presentation.support;

import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

@Slf4j
@ControllerAdvice
class RestClientErrorAdvice {

    @ExceptionHandler(RestClientResponseException.class)
    String handle(
            RestClientResponseException e,
            Authentication auth,
            Model model,
            HttpServletResponse response
    ) {
        int status = e.getStatusCode().value();

        if (status == 400) {
            log.error(
                    "Validation mismatch between client and resource server: {}",
                    e.getResponseBodyAsString(), e
            );
        } else if (e.getStatusCode().is5xxServerError()) {
            log.error("Resource server error: {}", status, e);
        } else if (status != 403 && status != 404 && status != 409) {
            log.warn("Unexpected response from resource server: {}", status, e);
        }

        response.setStatus(status);
        model.addAttribute("status", status);
        model.addAttribute("message", switch (status) {
            case 400, 422 -> "Invalid data";
            case 401 -> "Session expired, please sign in again";
            case 403 -> "Access denied";
            case 404 -> "Not found";
            case 409 -> "Already exists or already booked";
            default -> "Service error";
        });
        model.addAttribute("admin", isAdmin(auth));
        return "error/error";
    }

    @ExceptionHandler(ResourceAccessException.class)
    String unavailable(
            ResourceAccessException e,
            Authentication auth,
            Model model,
            HttpServletResponse response
    ) {
        log.error("Resource server is unavailable", e);
        response.setStatus(503);
        model.addAttribute("status", 503);
        model.addAttribute("message", "Service unavailable, try again later");
        model.addAttribute("admin", isAdmin(auth));
        return "error/error";
    }

    private static boolean isAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}