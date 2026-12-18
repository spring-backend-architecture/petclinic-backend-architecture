package dev.dmitriirussu.petclinic.client.presentation;

import dev.dmitriirussu.petclinic.client.presentation.support.FormErrors;
import dev.dmitriirussu.petclinic.client.infrastructure.VetClient;
import dev.dmitriirussu.petclinic.client.infrastructure.VisitClient;
import dev.dmitriirussu.petclinic.client.infrastructure.view.visit.SlotView;
import dev.dmitriirussu.petclinic.client.presentation.request.VisitRequest;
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

import org.springframework.web.bind.annotation.*;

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
        return createForm(ownerId, petId, vetId, date,
                new VisitRequest(vetId, null, ""), Map.of(), "", model);
    }

    @PostMapping
    String createVisit(
            @PathVariable UUID ownerId,
            @PathVariable Integer petId,
            @Valid @ModelAttribute("visitRequest") VisitRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (request.vetId() == null) {
            return "redirect:/owners/" + ownerId + "/pets/" + petId + "/visits/vets";
        }
        LocalDate date = request.startsAt() == null ? null : request.startsAt().toLocalDate();

        if (bindingResult.hasErrors()) {
            return createForm(ownerId, petId, request.vetId(), date, request,
                    formErrors.of(bindingResult), "", model);
        }
        try {
            visits.create(ownerId, petId, request);
        } catch (HttpClientErrorException.Conflict e) {
            return createForm(ownerId, petId, request.vetId(), date, request,
                    Map.of(), "This time is already taken, choose another", model);
        }

        redirectAttributes.addFlashAttribute("message", "Visit saved successfully");
        return "redirect:/owners/" + ownerId;
    }

    private String createForm(
            UUID ownerId,
            Integer petId,
            Integer vetId,
            @Nullable LocalDate date,
            VisitRequest request,
            Map<String, String> errors,
            String error,
            Model model
    ) {
        List<SlotView> slots = date == null ? List.of() : vets.findSlots(vetId, date);

        model.addAttribute("ownerPath", "/owners/" + ownerId);
        model.addAttribute("petId", petId);
        model.addAttribute("visitCreateView", visits.findCreateView(ownerId, petId));
        model.addAttribute("vet", vets.findById(vetId));
        model.addAttribute("visitRequest", request);
        model.addAttribute("date", date);
        model.addAttribute("slots", slots);
        model.addAttribute("hasFree", slots.stream().anyMatch(SlotView::free));
        model.addAttribute("errors", errors);
        model.addAttribute("error", error);
        return "visit/visit-create-form";
    }
}