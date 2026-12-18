package dev.dmitriirussu.petclinic.auth.server.presentation;

import dev.dmitriirussu.petclinic.auth.server.infrastructure.AccountLoginsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import dev.dmitriirussu.petclinic.auth.server.infrastructure.form.AddLoginForm;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;

import lombok.extern.slf4j.Slf4j;

import dev.dmitriirussu.petclinic.auth.server.infrastructure.support.FormErrors; // CHANGED


@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/logins")
public class AccountLoginsController {

    private final AccountLoginsService service;
    private final FormErrors formErrors; // CHANGED

    @GetMapping("/add")
    String form(Model model, CsrfToken csrf) {
        model.addAttribute("csrf", csrf);
        return "add-login";
    }

    @PostMapping("/add")
    String add(
            @AuthenticationPrincipal UserDetails user,
            @Valid @ModelAttribute("form") AddLoginForm form,
            BindingResult bindingResult,
            Model model,
            CsrfToken csrf
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("errors", formErrors.of(bindingResult));
            model.addAttribute("login", form.login() == null ? "" : form.login());
            model.addAttribute("csrf", csrf);
            return "add-login";
        }

        String error = switch (service.add(user.getUsername(), form.login())) {
            case OK -> {
                log.info("Login added: userId={}", user.getUsername());
                yield null;
            }
            case TAKEN -> "This login is already taken";
        };
        if (error == null) {
            return "redirect:/";
        }
        model.addAttribute("csrf", csrf);
        model.addAttribute("login", form.login());
        model.addAttribute("error", error);
        return "add-login";
    }

    @PostMapping("/delete")
    String delete(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam String login,
            RedirectAttributes redirect
    ) {
        String error = switch (service.remove(user.getUsername(), login)) {
            case OK -> {
                log.info("Login removed: userId={}", user.getUsername());
                yield null;
            }
            case LAST_LOGIN -> "The last login cannot be removed";
            case NOT_FOUND -> "Login not found";
        };
        if (error != null) {
            redirect.addFlashAttribute("error", error);
        }
        return "redirect:/";
    }
}