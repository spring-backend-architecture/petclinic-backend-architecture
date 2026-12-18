CREATE TABLE pets (
    id         INTEGER GENERATED ALWAYS AS IDENTITY,
    name       TEXT NOT NULL,
    birth_date DATE NOT NULL,
    type       TEXT NOT NULL,
    owner_id   UUID NOT NULL,

    CONSTRAINT pk_pet PRIMARY KEY (id),

    CONSTRAINT uq_pet_identity UNIQUE (owner_id, name, birth_date, type),

    CONSTRAINT chk_pet_name_length
        CHECK (length(name) BETWEEN 1 AND 30),

    CONSTRAINT chk_pet_birth_date_not_future
        CHECK (birth_date <= CURRENT_DATE + 1),

    CONSTRAINT fk_pet_type
        FOREIGN KEY (type) REFERENCES pet_types (name),

    CONSTRAINT fk_pet_owner
        FOREIGN KEY (owner_id) REFERENCES owners (id) ON DELETE CASCADE
);