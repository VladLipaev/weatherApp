-- liquibase formatted sql

-- changeset VladL:1783286474173-1
ALTER TABLE users
    ADD role VARCHAR(50);

-- changeset VladL:1783286474173-2
ALTER TABLE users
    ALTER COLUMN role SET NOT NULL;

