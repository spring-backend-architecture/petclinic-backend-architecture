package dev.dmitriirussu.petclinic.client.presentation;

import dev.dmitriirussu.petclinic.client.infrastructure.OwnerClient;
import dev.dmitriirussu.petclinic.client.infrastructure.view.ownergraph.OwnerView;
import dev.dmitriirussu.petclinic.client.presentation.support.FormErrors;
import dev.dmitriirussu.petclinic.client.presentation.request.OwnerRequest;
import dev.dmitriirussu.petclinic.client.infrastructure.view.ownergraph.PageView;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import dev.dmitriirussu.petclinic.client.infrastructure.view.ownergraph.OwnerListView;

import java.util.Map;
import java.util.UUID;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
@RequestMapping("/owners")
class OwnerController {

    private final FormErrors formErrors;

    private final OwnerClient owners;

    @GetMapping("/find")
    String showSearchForm() {
        return "owner-search";
    }

    @GetMapping("/me")
    String me(Principal principal) {
        return "redirect:/owners/" + principal.getName();
    }

    @GetMapping("/{ownerId}")
    String findById(@PathVariable UUID ownerId, Principal principal, Model model) {
        OwnerView owner;
        try {
            owner = owners.find(ownerId);
        } catch (HttpClientErrorException.NotFound e) {
            if (ownerId.toString().equals(principal.getName())) {
                // Current user has no owner profile yet
                return "redirect:/owners/new";
            }
            throw e;
        }
        model.addAttribute("owner", owner);
        model.addAttribute("ownerPath", "/owners/" + ownerId);
        model.addAttribute("petPath", "/owners/" + ownerId + "/pets");
        return "owner/result/owner-details";
    }

    @GetMapping("/search")
    String search(
            @RequestParam(required = false) String lastName,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            Model model
    ) {
        String query = lastName == null ? "" : lastName.strip();
        PageView<OwnerListView> result = owners.search(query, page);

        model.addAttribute("lastName", query);

        if (result.page().totalElements() == 0) {
            model.addAttribute("error", "No owners found");
            return "owner-search";
        }
        if (result.page().totalElements() == 1) {
            return "redirect:/owners/" + result.content().getFirst().id();
        }

        model.addAttribute("result", result);
        model.addAttribute("currentPage", page);
        return "owner/result/owners-list";
    }

    @GetMapping("/new")
    String showCreateForm(Model model) {
        model.addAttribute("ownerRequest", new OwnerRequest("", "", "", "", ""));
        return createForm(Map.of(), "", model);
    }

    @PostMapping("/new")
    String createOwner(
            @Valid @ModelAttribute("ownerRequest") OwnerRequest ownerRequest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return createForm(formErrors.of(bindingResult), "", model);
        }
        try {
            owners.create(ownerRequest);
        } catch (HttpClientErrorException.Conflict e) {
            return createForm(Map.of(), "Profile already exists", model);
        }

        redirectAttributes.addFlashAttribute("message", "Owner saved successfully");
        return "redirect:/owners/me";
    }

    @GetMapping("/{ownerId}/edit")
    String showEditForm(@PathVariable UUID ownerId, Model model) {
        var view = owners.findEditView(ownerId);

        model.addAttribute("ownerRequest", new OwnerRequest(
                view.firstName(),
                view.lastName(),
                view.street(),
                view.city(),
                view.telephone()
        ));
        return editForm("/owners/" + ownerId, Map.of(), model);
    }

    @PostMapping("/{ownerId}/edit")
    String updateOwner(
            @PathVariable UUID ownerId,
            @Valid @ModelAttribute("ownerRequest") OwnerRequest ownerRequest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        String ownerPath = "/owners/" + ownerId;

        if (bindingResult.hasErrors()) {
            return editForm(ownerPath, formErrors.of(bindingResult), model);
        }

        owners.update(ownerId, ownerRequest);

        redirectAttributes.addFlashAttribute("message", "Owner updated successfully");
        return "redirect:" + ownerPath;
    }

    private String createForm(Map<String, String> errors, String error, Model model) {
        model.addAttribute("errors", errors);
        model.addAttribute("error", error);
        return "owner/form/owner-create-form";
    }

    private String editForm(String ownerPath, Map<String, String> errors, Model model) {
        model.addAttribute("ownerPath", ownerPath);
        model.addAttribute("errors", errors);
        return "owner/form/owner-edit-form";
    }
}