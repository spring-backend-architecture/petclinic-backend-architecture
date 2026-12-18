package dev.dmitriirussu.petclinic.client.infrastructure;

import dev.dmitriirussu.petclinic.client.infrastructure.view.ownergraph.OwnerEditView;
import dev.dmitriirussu.petclinic.client.infrastructure.view.ownergraph.OwnerListView;
import dev.dmitriirussu.petclinic.client.infrastructure.view.ownergraph.OwnerView;
import dev.dmitriirussu.petclinic.client.infrastructure.view.ownergraph.PageView;
import dev.dmitriirussu.petclinic.client.presentation.request.OwnerRequest;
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

    public OwnerView find(UUID ownerId) {
        return restClient.get()
                .uri(BASE + "/{ownerId}", ownerId)
                .retrieve()
                .body(OwnerView.class);
    }

    public OwnerEditView findEditView(UUID ownerId) {
        return restClient.get()
                .uri(BASE + "/{ownerId}/edit", ownerId)
                .retrieve()
                .body(OwnerEditView.class);
    }

    public PageView<OwnerListView> search(@Nullable String lastNamePrefix, int page) {
        return restClient.get()
                .uri(builder -> builder
                        .path(BASE + "/search")
                        .queryParamIfPresent("lastNamePrefix",
                                Optional.ofNullable(lastNamePrefix).filter(s -> !s.isEmpty()))
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<PageView<OwnerListView>>() {});
    }

    /** Creates the owner profile of the current user; the id comes from the token. */
    public void create(OwnerRequest request) {
        restClient.post()
                .uri(BASE)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }

    public void update(UUID ownerId, OwnerRequest request) {
        restClient.put()
                .uri(BASE + "/{ownerId}", ownerId)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }
}