-- liquibase formatted sql

-- changeset VladL:1783283645042-1
CREATE TABLE cities
(
    id        UUID         NOT NULL,
    city      VARCHAR(255) NOT NULL,
    country   VARCHAR(255) NOT NULL,
    latitude  DECIMAL      NOT NULL,
    longitude DECIMAL      NOT NULL,
    enabled   BOOLEAN      NOT NULL,
    CONSTRAINT pk_cities PRIMARY KEY (id)
);

-- changeset VladL:1783283645042-2
CREATE TABLE users
(
    id       UUID         NOT NULL,
    username VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    enabled  BOOLEAN      NOT NULL,
    email    VARCHAR(255) NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (id)
);

-- changeset VladL:1783283645042-3
CREATE TABLE users_cities
(
    city_id UUID NOT NULL,
    user_id UUID NOT NULL
);

-- changeset VladL:1783283645042-4
ALTER TABLE users
    ADD CONSTRAINT uc_users_email UNIQUE (email);

-- changeset VladL:1783283645042-5
ALTER TABLE users
    ADD CONSTRAINT uc_users_username UNIQUE (username);

-- changeset VladL:1783283645042-6
ALTER TABLE users_cities
    ADD CONSTRAINT fk_usecit_on_city FOREIGN KEY (city_id) REFERENCES cities (id);

-- changeset VladL:1783283645042-7
ALTER TABLE users_cities
    ADD CONSTRAINT fk_usecit_on_user FOREIGN KEY (user_id) REFERENCES users (id);

-- changeset VladL:1783283645042-8

CREATE INDEX idx_users_username on users(username);
CREATE INDEX idx_users_email on users(email);
CREATE INDEX idx_cities_latlong on cities(latitude, longitude);
CREATE INDEX idx_cities_city on cities(city) where enabled = true;