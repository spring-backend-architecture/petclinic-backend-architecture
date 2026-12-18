CREATE TABLE vets (
    id         INTEGER NOT NULL,
    first_name TEXT   NOT NULL,
    last_name  TEXT   NOT NULL,
    specialty  TEXT   NOT NULL,

    CONSTRAINT pk_vet PRIMARY KEY (id),

    CONSTRAINT chk_vet_first_name_length
        CHECK (length(first_name) BETWEEN 2 AND 50),

    CONSTRAINT chk_vet_last_name_length
        CHECK (length(last_name) BETWEEN 2 AND 50),

    CONSTRAINT chk_vet_specialty_length
        CHECK (length(specialty) BETWEEN 2 AND 50)
);
