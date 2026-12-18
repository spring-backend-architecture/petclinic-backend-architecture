package dev.dmitriirussu.petclinic.auth.server.infrastructure.support;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.io.IOException;

@Slf4j
@ControllerAdvice
public class DbConstraintLogAdvice {

    @ExceptionHandler(DataIntegrityViolationException.class)
    void handle(DataIntegrityViolationException e,
                HttpServletRequest request,
                HttpServletResponse response) throws IOException {
        // only the first line: Postgres prints row values below it
        String reason = String.valueOf(e.getMostSpecificCause().getMessage())
                .lines().findFirst().orElse("");
        log.error("DB rejected validated data: {} {}: {}",
                request.getMethod(), request.getRequestURI(), reason);
        response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
    }
}