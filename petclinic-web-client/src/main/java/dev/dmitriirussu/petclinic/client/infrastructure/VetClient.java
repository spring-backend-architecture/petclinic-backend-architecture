package dev.dmitriirussu.petclinic.client.infrastructure;

import dev.dmitriirussu.petclinic.client.infrastructure.view.vet.VetView;
import dev.dmitriirussu.petclinic.client.infrastructure.view.visit.SlotView;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class VetClient {

    // Resource server path including the API version segment
    private static final String BASE = "/api/1/vets";

    private final RestClient restClient;

    public List<VetView> findAll() {
        return restClient.get()
                .uri(BASE)
                .retrieve()
                .body(new ParameterizedTypeReference<List<VetView>>() {});
    }

    public VetView findById(Integer vetId) {
        return restClient.get()
                .uri(BASE + "/{vetId}", vetId)
                .retrieve()
                .body(VetView.class);
    }

    public List<SlotView> findSlots(Integer vetId, LocalDate date) {
        return restClient.get()
                .uri(builder -> builder
                        .path(BASE + "/{vetId}/slots")
                        .queryParam("date", date)
                        .build(vetId))
                .retrieve()
                .body(new ParameterizedTypeReference<List<SlotView>>() {});
    }
}
