package dev.dmitriirussu.petclinic.auth.server.presentation;

import dev.dmitriirussu.petclinic.auth.server.infrastructure.PasswordChangeService;
import dev.dmitriirussu.petclinic.auth.server.infrastructure.form.PasswordChangeForm;
import lombok.RequiredArgsConstructor;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import dev.dmitriirussu.petclinic.auth.server.infrastructure.support.FormErrors; // CHANGED


@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/password")
public class PasswordChangeController {

    private final PasswordChangeService service;
    private final FormErrors formErrors; // CHANGED

    @GetMapping
    String form(Model model, CsrfToken csrf) {
        model.addAttribute("csrf", csrf);
        return "change-password";
    }

    @PostMapping
    String submit(
            @AuthenticationPrincipal UserDetails user,
            @Valid @ModelAttribute("form") PasswordChangeForm form,
            BindingResult bindingResult,
            Model model,
            CsrfToken csrf,
            RedirectAttributes redirect
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("errors", formErrors.of(bindingResult));
            model.addAttribute("csrf", csrf);
            return "change-password";
        }

        String error = switch (service.change(form)) {
            case OK -> {
                log.info("Password changed: userId={}", user.getUsername());
                yield null;
            }
            case WRONG_OLD_PASSWORD -> {
                log.warn("Wrong current password: userId={}", user.getUsername());
                yield "Current password is incorrect";
            }
            case PASSWORDS_MISMATCH -> "New passwords do not match";
        };
        if (error == null) {
            redirect.addFlashAttribute("message", "Password changed");
            return "redirect:/";
        }
        model.addAttribute("csrf", csrf);
        model.addAttribute("error", error);
        return "change-password";
    }
}