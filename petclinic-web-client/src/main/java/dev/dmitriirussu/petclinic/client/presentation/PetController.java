package dev.dmitriirussu.petclinic.client.presentation;

import dev.dmitriirussu.petclinic.client.presentation.support.FormErrors;
import dev.dmitriirussu.petclinic.client.infrastructure.PetClient;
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

import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.form.PetEditReadModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel.PetWriteModel;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/owners/{ownerId}/pets")
class PetController {

    private final FormErrors formErrors;

    private final PetClient pets;

    @GetMapping("/new")
    String showCreateForm(@PathVariable UUID ownerId, Model model) {
        return createForm(ownerId, new PetWriteModel("", null, ""), Map.of(), "", model);
    }

    @PostMapping
    String createPet(
            @PathVariable UUID ownerId,
            @Valid @ModelAttribute("writeModel") PetWriteModel writeModel,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return createForm(ownerId, writeModel, formErrors.of(bindingResult), "", model);
        }
        try {
            pets.create(ownerId, writeModel);
        } catch (HttpClientErrorException.Conflict e) {
            return createForm(ownerId, writeModel, Map.of(), "Such a pet already exists", model);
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
        var editModel = pets.findEditModel(ownerId, petId);
        var writeModel = new PetWriteModel(editModel.name(), editModel.birthDate(), editModel.type());

        return editForm(ownerId, petId, editModel, writeModel, Map.of(), "", model);
    }

    @PostMapping("/{petId}/edit")
    String updatePet(
            @PathVariable UUID ownerId,
            @PathVariable Integer petId,
            @Valid @ModelAttribute("writeModel") PetWriteModel writeModel,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return editForm(
                    ownerId, petId, pets.findEditModel(ownerId, petId),
                    writeModel, formErrors.of(bindingResult), "", model
            );
        }
        try {
            pets.update(ownerId, petId, writeModel);
        } catch (HttpClientErrorException.Conflict e) {
            return editForm(
                    ownerId, petId, pets.findEditModel(ownerId, petId),
                    writeModel, Map.of(), "Such a pet already exists", model
            );
        }

        redirectAttributes.addFlashAttribute("message", "Pet updated successfully");
        return "redirect:/owners/" + ownerId;
    }

    private String createForm(
            UUID ownerId,
            PetWriteModel writeModel,
            Map<String, String> errors,
            String error,
            Model model
    ) {
        model.addAttribute("ownerPath", "/owners/" + ownerId);
        model.addAttribute("petPath", "/owners/" + ownerId + "/pets");
        model.addAttribute("createModel", pets.findCreateModel(ownerId));
        model.addAttribute("writeModel", writeModel);
        model.addAttribute("errors", errors);
        model.addAttribute("error", error);
        return "pet/pet-create-form";
    }

    private String editForm(
            UUID ownerId,
            Integer petId,
            PetEditReadModel editModel,
            PetWriteModel writeModel,
            Map<String, String> errors,
            String error,
            Model model
    ) {
        model.addAttribute("ownerPath", "/owners/" + ownerId);
        model.addAttribute("petPath", "/owners/" + ownerId + "/pets");
        model.addAttribute("petId", petId);
        model.addAttribute("editModel", editModel);
        model.addAttribute("writeModel", writeModel);
        model.addAttribute("errors", errors);
        model.addAttribute("error", error);
        return "pet/pet-edit-form";
    }
}