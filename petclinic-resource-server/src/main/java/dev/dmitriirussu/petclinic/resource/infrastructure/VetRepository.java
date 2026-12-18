package dev.dmitriirussu.petclinic.resource.infrastructure;

import dev.dmitriirussu.petclinic.resource.infrastructure.support.SqlLoader;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class VetRepository {

    private static final String FIND_ALL =
            SqlLoader.load("sql/query/form/vet-find-all.sql");

    private static final String FIND_BY_ID =
            SqlLoader.load("sql/query/form/vet-find-by-id.sql");

    private static final String SLOTS_SQL =
            SqlLoader.load("sql/query/form/vet-busy-slots.sql");

    private final JdbcClient jdbc;

    public String findAll() {
        return jdbc.sql(FIND_ALL).query(String.class).single();
    }

    public Optional<String> findById(Integer id) {
        return jdbc.sql(FIND_BY_ID).param(id).query(String.class).optional();
    }

    public String findSlots(Integer vetId, LocalDate date, LocalDateTime now) {
        return jdbc.sql(SLOTS_SQL).params(date, now, vetId).query(String.class).single();
    }
}
