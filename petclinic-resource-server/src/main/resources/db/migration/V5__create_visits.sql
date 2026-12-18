CREATE TABLE visits (
    id          INTEGER GENERATED ALWAYS AS IDENTITY,
    starts_at   TIMESTAMP NOT NULL,
    description TEXT      NOT NULL,
    vet_id      INTEGER      NOT NULL,
    pet_id      INTEGER      NOT NULL,

    CONSTRAINT pk_visit PRIMARY KEY (id),

    CONSTRAINT uq_visit_pet_slot UNIQUE (pet_id, starts_at),

    CONSTRAINT uq_visit_vet_slot UNIQUE (vet_id, starts_at),

    CONSTRAINT chk_visit_description_length
        CHECK (length(description) BETWEEN 1 AND 255),

    CONSTRAINT fk_visit_vet
        FOREIGN KEY (vet_id) REFERENCES vets (id),

    CONSTRAINT fk_visit_pet
        FOREIGN KEY (pet_id) REFERENCES pets (id) ON DELETE CASCADE
);