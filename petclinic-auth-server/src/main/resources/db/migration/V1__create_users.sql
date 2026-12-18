
-- Standard Spring Security schema (PostgreSQL). username here is the account UUID
-- stored as a string. The key never changes, so ON UPDATE CASCADE is not needed.
--
-- Plain VARCHAR is case-sensitive in PostgreSQL. Case-insensitivity for logins is
-- provided by the application: logins are normalized (stripped, lower case) before
-- every insert and lookup, see Logins.normalize.
CREATE TABLE users (
    username VARCHAR(50)  NOT NULL,
    password VARCHAR(500) NOT NULL,
    enabled  BOOLEAN      NOT NULL,

    CONSTRAINT pk_users PRIMARY KEY (username)
);


