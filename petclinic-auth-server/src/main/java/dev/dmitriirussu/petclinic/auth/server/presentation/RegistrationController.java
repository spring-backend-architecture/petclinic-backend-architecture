package dev.dmitriirussu.petclinic.auth.server.presentation;

import dev.dmitriirussu.petclinic.auth.server.infrastructure.RegistrationService;
import dev.dmitriirussu.petclinic.auth.server.infrastructure.form.RegistrationForm;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import dev.dmitriirussu.petclinic.auth.server.infrastructure.support.FormErrors; // CHANGED

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/register")
public class RegistrationController {

    private final RegistrationService service;
    private final FormErrors formErrors; // CHANGED

    @GetMapping
    String form(Model model, CsrfToken csrf) {
        model.addAttribute("form", new RegistrationForm("", "", ""));
        model.addAttribute("csrf", csrf);
        return "register";
    }

    @PostMapping
    String submit(
            @Valid @ModelAttribute("form") RegistrationForm form,
            BindingResult bindingResult,
            Model model,
            CsrfToken csrf
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("errors", formErrors.of(bindingResult));
            model.addAttribute("csrf", csrf);
            return "register";
        }

        var registration = service.register(form);
        String error = switch (registration.result()) {
            case OK -> {
                log.info("Account registered: userId={}", registration.userId());
                yield null;
            }
            case PASSWORDS_MISMATCH -> "Passwords do not match";
            case PHONE_TAKEN -> "This phone is already registered";
        };
        if (error == null) {
            return "redirect:/login";
        }
        model.addAttribute("csrf", csrf);
        model.addAttribute("error", error);
        return "register";
    }
}