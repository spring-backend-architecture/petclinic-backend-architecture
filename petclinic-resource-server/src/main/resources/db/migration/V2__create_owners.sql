CREATE TABLE owners (
    id         UUID   NOT NULL,
    first_name TEXT   NOT NULL,
    last_name  TEXT   NOT NULL,
    street     TEXT   NOT NULL,
    city       TEXT   NOT NULL,
    telephone  TEXT   NOT NULL,

    CONSTRAINT pk_owner PRIMARY KEY (id),

    CONSTRAINT chk_owner_telephone_length
        CHECK (length(telephone) BETWEEN 5 AND 20),

    CONSTRAINT chk_owner_first_name_length
        CHECK (length(first_name) BETWEEN 2 AND 50),

    CONSTRAINT chk_owner_last_name_length
        CHECK (length(last_name) BETWEEN 2 AND 50),

    CONSTRAINT chk_owner_street_length
        CHECK (length(street) BETWEEN 1 AND 100),

    CONSTRAINT chk_owner_city_length
        CHECK (length(city) BETWEEN 1 AND 50)
);