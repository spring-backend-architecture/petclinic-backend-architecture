package dev.dmitriirussu.petclinic.client.presentation;

import dev.dmitriirussu.petclinic.client.infrastructure.VetClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/vets")
@RequiredArgsConstructor
class VetController {

    private final VetClient vets;

    @GetMapping
    String findAll(Model model) {
        model.addAttribute("vets", vets.findAll());
        return "vet/vets-list";
    }
}