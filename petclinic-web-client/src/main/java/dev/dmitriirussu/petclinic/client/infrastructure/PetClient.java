package dev.dmitriirussu.petclinic.client.infrastructure;

import dev.dmitriirussu.petclinic.client.infrastructure.view.pet.PetCreateView;
import dev.dmitriirussu.petclinic.client.infrastructure.view.pet.PetEditView;
import dev.dmitriirussu.petclinic.client.presentation.request.PetRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PetClient {

    private static final String BASE = "/api/1/owners/{ownerId}/pets";

    private final RestClient restClient;

    public PetCreateView findCreateView(UUID ownerId) {
        return restClient.get()
                .uri(BASE + "/new", ownerId)
                .retrieve()
                .body(PetCreateView.class);
    }

    public PetEditView findEditView(UUID ownerId, Integer petId) {
        return restClient.get()
                .uri(BASE + "/{petId}/edit", ownerId, petId)
                .retrieve()
                .body(PetEditView.class);
    }

    public void create(UUID ownerId, PetRequest request) {
        restClient.post()
                .uri(BASE, ownerId)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }

    public void update(UUID ownerId, Integer petId, PetRequest request) {
        restClient.put()
                .uri(BASE + "/{petId}", ownerId, petId)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }
}