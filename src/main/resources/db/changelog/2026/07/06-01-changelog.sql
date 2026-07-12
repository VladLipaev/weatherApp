-- changeset VladL:1783283645043-1

ALTER TABLE users_cities drop constraint fk_usecit_on_city;
ALTER TABLE users_cities drop constraint fk_usecit_on_user;

ALTER TABLE public.users_cities
    ADD CONSTRAINT fk_usecit_on_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;

ALTER TABLE public.users_cities
    ADD CONSTRAINT fk_usecit_on_city
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;