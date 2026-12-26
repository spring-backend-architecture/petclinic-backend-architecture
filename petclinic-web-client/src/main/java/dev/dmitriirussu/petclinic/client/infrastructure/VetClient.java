package dev.dmitriirussu.petclinic.client.infrastructure;

import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.form.SlotCreateReadModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.vet.VetReadModel;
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

    public VetReadModel findById(Integer vetId) {
        return restClient.get()
                .uri(BASE + "/{vetId}", vetId)
                .retrieve()
                .body(VetReadModel.class);
    }

    public List<VetReadModel> findAll() {
        return restClient.get()
                .uri(BASE)
                .retrieve()
                .body(new ParameterizedTypeReference<List<VetReadModel>>() {});
    }

    public List<SlotCreateReadModel> findSlots(Integer vetId, LocalDate date) {
        return restClient.get()
                .uri(builder -> builder
                        .path(BASE + "/{vetId}/slots")
                        .queryParam("date", date)
                        .build(vetId))
                .retrieve()
                .body(new ParameterizedTypeReference<List<SlotCreateReadModel>>() {});
    }
}
