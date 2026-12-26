package dev.dmitriirussu.petclinic.client.infrastructure;

import dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel.VisitWriteModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.form.VisitCreateReadModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class VisitClient {

    private static final String BASE = "/api/1/owners/{ownerId}/pets/{petId}/visits";

    private final RestClient restClient;

    public void create(UUID ownerId, Integer petId, VisitWriteModel writeModel) {
        restClient.post()
                .uri(BASE, ownerId, petId)
                .body(writeModel)
                .retrieve()
                .toBodilessEntity();
    }

    public VisitCreateReadModel findCreateModel(UUID ownerId, Integer petId) {
        return restClient.get()
                .uri(BASE + "/new", ownerId, petId)
                .retrieve()
                .body(VisitCreateReadModel.class);
    }
}