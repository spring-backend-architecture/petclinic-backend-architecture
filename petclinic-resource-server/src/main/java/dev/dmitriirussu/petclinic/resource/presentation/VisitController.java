package dev.dmitriirussu.petclinic.resource.presentation;

import dev.dmitriirussu.petclinic.resource.infrastructure.VisitRepository;
import dev.dmitriirussu.petclinic.resource.presentation.request.VisitRequest;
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
        path = "/api/{version}/owners/{ownerId}/pets/{petId}/visits",
        version = "1",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
class VisitController {
    private final VisitRepository visitRepository;

    @AdminOrSelf
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createVisit(
            @OwnerId UUID ownerId,
            @PathVariable Integer petId,
            @Valid @RequestBody VisitRequest request
    ) {
        requireFound(visitRepository.create(request.withPetIdAndOwnerId(petId, ownerId)));
        log.info(
                "event=visit_booked ownerId={} petId={} vetId={} startsAt={}",
                ownerId, petId, request.vetId(), request.startsAt()
        );
    }

    @AdminOrSelf
    @GetMapping("/new")
    public String findCreateForm(
            @OwnerId UUID ownerId,
            @PathVariable Integer petId
    ) {
        return visitRepository.findCreateForm(ownerId, petId).orElseThrow(NotFound::notFound);
    }
}