package dev.dmitriirussu.petclinic.resource.infrastructure;

import dev.dmitriirussu.petclinic.resource.infrastructure.support.SqlLoader;
import dev.dmitriirussu.petclinic.resource.presentation.request.VisitRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class VisitRepository {

    private static final String CREATE =
            SqlLoader.load("sql/command/visit-create.sql");

    private static final String CREATE_FORM =
            SqlLoader.load("sql/query/form/visit-create-form.sql");

    private final JdbcClient jdbc;

    public boolean create(VisitRequest request) {
        return jdbc.sql(CREATE).paramSource(request).update() == 1;
    }

    public Optional<String> findCreateForm(UUID ownerId, Integer petId) {
        return jdbc.sql(CREATE_FORM).params(petId, ownerId).query(String.class).optional();
    }
}