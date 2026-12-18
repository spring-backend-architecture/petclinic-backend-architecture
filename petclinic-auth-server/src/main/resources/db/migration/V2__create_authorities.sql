
CREATE TABLE authorities (
    username  VARCHAR(50) NOT NULL,
    authority VARCHAR(50) NOT NULL,

    CONSTRAINT pk_authorities PRIMARY KEY (username, authority),

    CONSTRAINT fk_authorities_users
        FOREIGN KEY (username)
            REFERENCES users (username) ON DELETE CASCADE
);

CREATE UNIQUE INDEX ix_auth_username ON authorities (username, authority);
