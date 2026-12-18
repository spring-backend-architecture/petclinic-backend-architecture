
-- Logins (email, phone, etc.) -> account key.
-- An account may have several logins. Adding, removing or changing a login
-- touches only this table; the account key stays the same.
--
-- Logins are stored normalized. The application normalizes before every write;
-- the CHECK below is a safety net for writes that bypass the code (manual SQL, imports).
-- Together with the primary key it makes logins unique over the normalized value.
--
-- Notes:
--   * trim() in PostgreSQL strips spaces only, Java strip() strips all Unicode
--     whitespace, so the code stays the source of truth.
--   * lower() for non-ASCII characters depends on the database collation,
--     the code uses Locale.ROOT.
CREATE TABLE logins (
    login   VARCHAR(50) NOT NULL,
    user_id VARCHAR(50) NOT NULL,

    CONSTRAINT pk_logins PRIMARY KEY (login),

    CONSTRAINT ck_logins_phone_digits CHECK (login ~ '^[0-9]{10,11}$'),

    CONSTRAINT fk_logins_users
        FOREIGN KEY (user_id)
        REFERENCES users (username)
        ON DELETE CASCADE
);

CREATE INDEX ix_logins_user_id ON logins (user_id);
