package dev.dmitriirussu.petclinic.resource.presentation;

import dev.dmitriirussu.petclinic.resource.infrastructure.VetRepository;
import dev.dmitriirussu.petclinic.resource.presentation.exception.NotFound;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping(
        path = "/api/{version}/vets",
        version = "1",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
class VetController {
    private final VetRepository vetRepository;

    @GetMapping
    public String findAll() {
        return vetRepository.findAll();
    }

    @GetMapping("/{vetId}")
    public String findById(@PathVariable Integer vetId) {
        return vetRepository.findById(vetId).orElseThrow(NotFound::notFound);
    }

    @GetMapping("/{vetId}/slots")
    public String slots(
            @PathVariable Integer vetId,
            @RequestParam LocalDate date
    ) {
        return vetRepository.findSlots(vetId, date, LocalDateTime.now());
    }
}
