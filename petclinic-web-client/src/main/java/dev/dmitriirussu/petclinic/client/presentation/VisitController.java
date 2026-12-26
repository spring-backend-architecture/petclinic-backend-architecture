package dev.dmitriirussu.petclinic.client.presentation;

import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.form.SlotCreateReadModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel.VisitWriteModel;
import dev.dmitriirussu.petclinic.client.presentation.support.FormErrors;
import dev.dmitriirussu.petclinic.client.infrastructure.VetClient;
import dev.dmitriirussu.petclinic.client.infrastructure.VisitClient;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
@RequestMapping("/owners/{ownerId}/pets/{petId}/visits")
class VisitController {

    private final FormErrors formErrors;

    private final VetClient vets;
    private final VisitClient visits;

    @GetMapping("/vets")
    String showVets(
            @PathVariable UUID ownerId,
            @PathVariable Integer petId,
            Model model
    ) {
        model.addAttribute("vets", vets.findAll());
        model.addAttribute("ownerPath", "/owners/" + ownerId);
        model.addAttribute("petId", petId);
        return "visit/visit-vets";
    }

    @GetMapping("/new")
    String showCreateForm(
            @PathVariable UUID ownerId,
            @PathVariable Integer petId,
            @RequestParam Integer vetId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,
            Model model
    ) {
        return createForm(
                ownerId, petId, vetId, date,
                new VisitWriteModel(vetId, null, ""),
                Map.of(), "", model
        );
    }

    @PostMapping
    String createVisit(
            @PathVariable UUID ownerId,
            @PathVariable Integer petId,
            @Valid @ModelAttribute("writeModel") VisitWriteModel writeModel,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (writeModel.vetId() == null) {
            return "redirect:/owners/" + ownerId + "/pets/" + petId + "/visits/vets";
        }
        LocalDate date = writeModel.startsAt() == null ? null : writeModel.startsAt().toLocalDate();

        if (bindingResult.hasErrors()) {
            return createForm(
                    ownerId, petId, writeModel.vetId(), date, writeModel,
                    formErrors.of(bindingResult), "", model
            );
        }
        try {
            visits.create(ownerId, petId, writeModel);
        } catch (HttpClientErrorException.Conflict e) {
            return createForm(
                    ownerId, petId, writeModel.vetId(), date, writeModel,
                    Map.of(), "This time is already taken, choose another", model
            );
        }

        redirectAttributes.addFlashAttribute("message", "Visit saved successfully");
        return "redirect:/owners/" + ownerId;
    }

    private String createForm(
            UUID ownerId,
            Integer petId,
            Integer vetId,
            @Nullable LocalDate date,
            VisitWriteModel writeModel,
            Map<String, String> errors,
            String error,
            Model model
    ) {
        List<SlotCreateReadModel> slots = date == null ? List.of() : vets.findSlots(vetId, date);

        model.addAttribute("ownerPath", "/owners/" + ownerId);
        model.addAttribute("petId", petId);
        model.addAttribute("createModel", visits.findCreateModel(ownerId, petId));
        model.addAttribute("vet", vets.findById(vetId));
        model.addAttribute("writeModel", writeModel);
        model.addAttribute("date", date);
        model.addAttribute("slots", slots);
        model.addAttribute("hasFree", slots.stream().anyMatch(SlotCreateReadModel::free));
        model.addAttribute("errors", errors);
        model.addAttribute("error", error);
        return "visit/visit-create-form";
    }
}