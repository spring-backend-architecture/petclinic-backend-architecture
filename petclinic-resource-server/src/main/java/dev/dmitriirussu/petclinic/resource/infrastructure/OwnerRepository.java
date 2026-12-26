package dev.dmitriirussu.petclinic.resource.infrastructure;

import dev.dmitriirussu.petclinic.resource.infrastructure.model.OwnerWriteModel;
import dev.dmitriirussu.petclinic.resource.infrastructure.support.SqlLoader;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class OwnerRepository {

    private static final String CREATE =
            SqlLoader.load("sql/command/owner-create.sql");

    private static final String UPDATE =
            SqlLoader.load("sql/command/owner-update.sql");

    private static final String DETAILS =
            SqlLoader.load("sql/query/find-owner.sql");

    private static final String LIST =
            SqlLoader.load("sql/query/find-owner-list.sql");

    private static final String EDIT_FORM =
            SqlLoader.load("sql/query/form/owner-edit-form.sql");

    private final JdbcClient jdbc;

    public void create(OwnerWriteModel model) {
        jdbc.sql(CREATE).paramSource(model).update();
    }

    public boolean update(OwnerWriteModel model) {
        return jdbc.sql(UPDATE).paramSource(model).update() == 1;
    }

    public Optional<String> findById(UUID id) {
        return jdbc.sql(DETAILS).param(id).query(String.class).optional();
    }

    public String search(String lastNamePrefix, Pageable pageable) {
        return jdbc.sql(LIST)
                .param("lastNamePrefix", lastNamePrefix)
                .param("size", pageable.getPageSize())
                .param("offset", pageable.getOffset())
                .param("pageNumber", pageable.getPageNumber())
                .query(String.class)
                .single();
    }

    public Optional<String> findEditForm(UUID id) {
        return jdbc.sql(EDIT_FORM).param(id).query(String.class).optional();
    }
}
