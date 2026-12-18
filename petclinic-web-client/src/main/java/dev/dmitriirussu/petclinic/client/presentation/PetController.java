package dev.dmitriirussu.petclinic.client.presentation;

import dev.dmitriirussu.petclinic.client.infrastructure.view.pet.PetEditView;
import dev.dmitriirussu.petclinic.client.presentation.support.FormErrors;
import dev.dmitriirussu.petclinic.client.infrastructure.PetClient;
import dev.dmitriirussu.petclinic.client.presentation.request.PetRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
@RequestMapping("/owners/{ownerId}/pets")
class PetController {

    private final FormErrors formErrors;

    private final PetClient pets;

    @GetMapping("/new")
    String showCreateForm(@PathVariable UUID ownerId, Model model) {
        return createForm(ownerId, new PetRequest("", null, ""), Map.of(), "", model);
    }

    @PostMapping
    String createPet(
            @PathVariable UUID ownerId,
            @Valid @ModelAttribute("petRequest") PetRequest petRequest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return createForm(ownerId, petRequest, formErrors.of(bindingResult), "", model);
        }
        try {
            pets.create(ownerId, petRequest);
        } catch (HttpClientErrorException.Conflict e) {
            return createForm(ownerId, petRequest, Map.of(), "Such a pet already exists", model);
        }

        redirectAttributes.addFlashAttribute("message", "Pet saved successfully");
        return "redirect:/owners/" + ownerId;
    }

    @GetMapping("/{petId}/edit")
    String showEditForm(
            @PathVariable UUID ownerId,
            @PathVariable Integer petId,
            Model model
    ) {
        var view = pets.findEditView(ownerId, petId);
        var petRequest = new PetRequest(view.name(), view.birthDate(), view.type());

        return editForm(ownerId, petId, view, petRequest, Map.of(), "", model);
    }

    @PostMapping("/{petId}/edit")
    String updatePet(
            @PathVariable UUID ownerId,
            @PathVariable Integer petId,
            @Valid @ModelAttribute("petRequest") PetRequest petRequest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return editForm(ownerId, petId, pets.findEditView(ownerId, petId),
                    petRequest, formErrors.of(bindingResult), "", model);
        }
        try {
            pets.update(ownerId, petId, petRequest);
        } catch (HttpClientErrorException.Conflict e) {
            return editForm(ownerId, petId, pets.findEditView(ownerId, petId),
                    petRequest, Map.of(), "Such a pet already exists", model);
        }

        redirectAttributes.addFlashAttribute("message", "Pet updated successfully");
        return "redirect:/owners/" + ownerId;
    }

    private String createForm(
            UUID ownerId,
            PetRequest petRequest,
            Map<String, String> errors,
            String error,
            Model model
    ) {
        model.addAttribute("ownerPath", "/owners/" + ownerId);
        model.addAttribute("petPath", "/owners/" + ownerId + "/pets");
        model.addAttribute("petCreateView", pets.findCreateView(ownerId));
        model.addAttribute("petRequest", petRequest);
        model.addAttribute("errors", errors);
        model.addAttribute("error", error);
        return "pet/pet-create-form";
    }

    private String editForm(
            UUID ownerId,
            Integer petId,
            PetEditView view,
            PetRequest petRequest,
            Map<String, String> errors,
            String error,
            Model model
    ) {
        model.addAttribute("ownerPath", "/owners/" + ownerId);
        model.addAttribute("petPath", "/owners/" + ownerId + "/pets");
        model.addAttribute("petId", petId);
        model.addAttribute("petEditView", view);
        model.addAttribute("petRequest", petRequest);
        model.addAttribute("errors", errors);
        model.addAttribute("error", error);
        return "pet/pet-edit-form";
    }
}