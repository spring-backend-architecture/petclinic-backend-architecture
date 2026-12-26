package dev.dmitriirussu.petclinic.client.infrastructure.model.readmodel.ownergraph.page;

import java.util.List;

public record PageView<T>(List<T> content, Meta page) {

    public record Meta(int size, int number, long totalElements, int totalPages) {}

    public int totalPages() {
        return page.totalPages();
    }

    public boolean isEmpty() {
        return content.isEmpty();
    }
}
