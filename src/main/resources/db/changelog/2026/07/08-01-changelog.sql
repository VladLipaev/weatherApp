-- liquibase formatted sql

-- changeset VladL:1783533328336-1
ALTER TABLE cities
    ADD updated_at TIMESTAMP WITHOUT TIME ZONE;
ALTER TABLE cities
    ADD weather_info JSONB;

