package dev.dmitriirussu.petclinic.client.presentation.support;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
class LandingController {

    @GetMapping("/auth")
    String landing(@ModelAttribute("admin") boolean admin) {
        return admin
                ? "redirect:/owners/find"
                : "redirect:/owners/me";
    }
}