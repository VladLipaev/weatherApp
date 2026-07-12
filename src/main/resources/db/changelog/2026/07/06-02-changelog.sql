-- changeset VladL:1783283645043-2

ALTER TABLE users_cities drop constraint fk_usecit_on_city;

ALTER TABLE public.users_cities
    ADD CONSTRAINT fk_usecit_on_city
        FOREIGN KEY (city_id) REFERENCES cities(id) ON DELETE CASCADE;