package dev.dmitriirussu.petclinic.resource.presentation;

import dev.dmitriirussu.petclinic.resource.infrastructure.OwnerRepository;
import dev.dmitriirussu.petclinic.resource.infrastructure.model.OwnerWriteModel;
import dev.dmitriirussu.petclinic.resource.presentation.support.AdminOrSelf;
import dev.dmitriirussu.petclinic.resource.presentation.exception.NotFound;
import dev.dmitriirussu.petclinic.resource.presentation.support.OwnerId;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import static dev.dmitriirussu.petclinic.resource.presentation.exception.NotFound.requireFound;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(
        path = "/api/{version}/owners",
        version = "1",
        produces = MediaType.APPLICATION_JSON_VALUE
)
class OwnerController {
    private final OwnerRepository ownerRepository;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createOwner(
            @OwnerId UUID ownerId,
            @Valid @RequestBody OwnerWriteModel model
    ) {
        ownerRepository.create(model.withId(ownerId));
        log.info("event=owner_created ownerId={}", ownerId);
    }

    @AdminOrSelf
    @PutMapping("/{ownerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateOwner(
            @OwnerId UUID ownerId,
            @Valid @RequestBody OwnerWriteModel model
    ) {
        requireFound(ownerRepository.update(model.withId(ownerId)));
        log.info("event=owner_updated ownerId={}", ownerId);
    }

    @AdminOrSelf
    @GetMapping("/{ownerId}")
    public String findById(@OwnerId UUID ownerId) {
        return ownerRepository.findById(ownerId).orElseThrow(NotFound::notFound);
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public String search(
            @RequestParam(required = false) String lastNamePrefix,
            @RequestParam(defaultValue = "1") @Min(1) int page
    ) {
        return ownerRepository.search(lastNamePrefix, PageRequest.of(page - 1, 5));
    }

    @AdminOrSelf
    @GetMapping("/{ownerId}/edit")
    public String findEditForm(@OwnerId UUID ownerId) {
        return ownerRepository.findEditForm(ownerId).orElseThrow(NotFound::notFound);
    }
}