package dev.dmitriirussu.petclinic.client.infrastructure;

import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.form.OwnerEditReadModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.ownergraph.OwnerListReadModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.ownergraph.OwnerReadModel;
import dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.ownergraph.page.PageView;

import dev.dmitriirussu.petclinic.client.infrastructure.model.writemodel.OwnerWriteModel;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OwnerClient {

    // Resource server path including the API version segment
    private static final String BASE = "/api/1/owners";

    private final RestClient restClient;

    /** Creates the owner profile of the current user; the id comes from the token. */
    public void create(OwnerWriteModel in) {
        restClient.post()
                .uri(BASE)
                .body(in)
                .retrieve()
                .toBodilessEntity();
    }

    public void update(UUID ownerId, OwnerWriteModel in) {
        restClient.put()
                .uri(BASE + "/{ownerId}", ownerId)
                .body(in)
                .retrieve()
                .toBodilessEntity();
    }

    public OwnerReadModel find(UUID ownerId) {
        return restClient.get()
                .uri(BASE + "/{ownerId}", ownerId)
                .retrieve()
                .body(OwnerReadModel.class);
    }

    public PageView<OwnerListReadModel> search(@Nullable String lastNamePrefix, int page) {
        return restClient.get()
                .uri(builder -> builder
                        .path(BASE + "/search")
                        .queryParamIfPresent("lastNamePrefix",
                                Optional.ofNullable(lastNamePrefix).filter(s -> !s.isEmpty()))
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<PageView<OwnerListReadModel>>() {});
    }

    public OwnerEditReadModel findEditModel(UUID ownerId) {
        return restClient.get()
                .uri(BASE + "/{ownerId}/edit", ownerId)
                .retrieve()
                .body(OwnerEditReadModel.class);
    }
}