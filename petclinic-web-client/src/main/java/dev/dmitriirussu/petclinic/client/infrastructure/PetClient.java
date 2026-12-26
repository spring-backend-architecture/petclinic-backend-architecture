package dev.dmitriirussu.petclinic.client.infrastructure;

import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.form.PetCreateReadModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.form.PetEditReadModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel.PetWriteModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PetClient {

    private static final String BASE = "/api/1/owners/{ownerId}/pets";

    private final RestClient restClient;

    public void create(UUID ownerId, PetWriteModel writeModel) {
        restClient.post()
                .uri(BASE, ownerId)
                .body(writeModel)
                .retrieve()
                .toBodilessEntity();
    }

    public void update(UUID ownerId, Integer petId, PetWriteModel writeModel) {
        restClient.put()
                .uri(BASE + "/{petId}", ownerId, petId)
                .body(writeModel)
                .retrieve()
                .toBodilessEntity();
    }

    public PetCreateReadModel findCreateModel(UUID ownerId) {
        return restClient.get()
                .uri(BASE + "/new", ownerId)
                .retrieve()
                .body(PetCreateReadModel.class);
    }

    public PetEditReadModel findEditModel(UUID ownerId, Integer petId) {
        return restClient.get()
                .uri(BASE + "/{petId}/edit", ownerId, petId)
                .retrieve()
                .body(PetEditReadModel.class);
    }
}