package dev.dmitriirussu.petclinic.resource.presentation;

import dev.dmitriirussu.petclinic.resource.infrastructure.PetRepository;
import dev.dmitriirussu.petclinic.resource.infrastructure.model.PetWriteModel;
import dev.dmitriirussu.petclinic.resource.presentation.support.AdminOrSelf;
import dev.dmitriirussu.petclinic.resource.presentation.exception.NotFound;
import dev.dmitriirussu.petclinic.resource.presentation.support.OwnerId;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import static dev.dmitriirussu.petclinic.resource.presentation.exception.NotFound.requireFound;

@Slf4j
@RestController
@RequestMapping(
        path = "/api/{version}/owners/{ownerId}/pets",
        version = "1",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
class PetController {
    private final PetRepository petRepository;

    @AdminOrSelf
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public void createPet(
            @OwnerId UUID ownerId,
            @Valid @RequestBody PetWriteModel model
    ) {
        requireFound(petRepository.create(model.withOwnerId(ownerId)));
        log.info("event=pet_created ownerId={}", ownerId);
    }

    @AdminOrSelf
    @PutMapping("/{petId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updatePet(
            @OwnerId UUID ownerId,
            @PathVariable Integer petId,
            @Valid @RequestBody PetWriteModel model
    ) {
        requireFound(petRepository.update(model.withPetIdAndOwnerId(petId, ownerId)));
        log.info("event=pet_updated ownerId={} petId={}", ownerId, petId);
    }

    @AdminOrSelf
    @GetMapping("/new")
    public String findCreateForm(@OwnerId UUID ownerId) {
        return petRepository.findCreateForm(ownerId).orElseThrow(NotFound::notFound);
    }

    @AdminOrSelf
    @GetMapping("/{petId}/edit")
    public String findEditForm(
            @OwnerId UUID ownerId,
            @PathVariable Integer petId
    ) {
        return petRepository.findEditForm(ownerId, petId).orElseThrow(NotFound::notFound);
    }
}