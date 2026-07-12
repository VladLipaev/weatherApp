-- liquibase formatted sql

-- changeset VladL:1783286474173-4

ALTER TABLE cities ADD CONSTRAINT uk_cities_lat_lon UNIQUE (latitude, longitude);