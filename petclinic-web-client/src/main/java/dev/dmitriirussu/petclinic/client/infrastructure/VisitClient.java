package dev.dmitriirussu.petclinic.client.infrastructure;

import dev.dmitriirussu.petclinic.client.infrastructure.view.visit.VisitCreateView;
import dev.dmitriirussu.petclinic.client.presentation.request.VisitRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class VisitClient {

    private static final String BASE = "/api/1/owners/{ownerId}/pets/{petId}/visits";

    private final RestClient restClient;

    public VisitCreateView findCreateView(UUID ownerId, Integer petId) {
        return restClient.get()
                .uri(BASE + "/new", ownerId, petId)
                .retrieve()
                .body(VisitCreateView.class);
    }

    public void create(UUID ownerId, Integer petId, VisitRequest request) {
        restClient.post()
                .uri(BASE, ownerId, petId)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }
}