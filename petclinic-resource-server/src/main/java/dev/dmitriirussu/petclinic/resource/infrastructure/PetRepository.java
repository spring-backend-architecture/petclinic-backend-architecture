package dev.dmitriirussu.petclinic.resource.infrastructure;

import dev.dmitriirussu.petclinic.resource.infrastructure.support.SqlLoader;
import dev.dmitriirussu.petclinic.resource.presentation.request.PetRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class PetRepository {

    private static final String CREATE =
            SqlLoader.load("sql/command/pet-create.sql");

    private static final String UPDATE =
            SqlLoader.load("sql/command/pet-update.sql");

    private static final String CREATE_FORM =
            SqlLoader.load("sql/query/form/pet-create-form.sql");

    private static final String EDIT_FORM =
            SqlLoader.load("sql/query/form/pet-edit-form.sql");

    private final JdbcClient jdbc;

    public boolean create(PetRequest request) {
        return jdbc.sql(CREATE).paramSource(request).update() == 1;
    }

    public boolean update(PetRequest request) {
        return jdbc.sql(UPDATE).paramSource(request).update() == 1;
    }

    public Optional<String> findCreateForm(UUID ownerId) {
        return jdbc.sql(CREATE_FORM).param(ownerId).query(String.class).optional();
    }

    public Optional<String> findEditForm(UUID ownerId, Integer petId) {
        return jdbc.sql(EDIT_FORM).params(petId, ownerId).query(String.class).optional();
    }
}