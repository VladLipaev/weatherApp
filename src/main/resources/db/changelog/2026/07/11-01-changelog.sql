-- liquibase formatted sql

-- changeset VladL:1783774164138-1
CREATE TABLE verification_codes
(
    id          UUID                        NOT NULL,
    code        VARCHAR(255)                NOT NULL,
    user_id     UUID                        NOT NULL,
    expiry_date TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    CONSTRAINT pk_verification_codes PRIMARY KEY (id)
);

-- changeset VladL:1783774164138-2
ALTER TABLE verification_codes
    ADD CONSTRAINT uc_verification_codes_code UNIQUE (code);

-- changeset VladL:1783774164138-3
ALTER TABLE verification_codes
    ADD CONSTRAINT uc_verification_codes_user UNIQUE (user_id);

-- changeset VladL:1783774164138-4
ALTER TABLE verification_codes
    ADD CONSTRAINT FK_VERIFICATION_CODES_ON_USER FOREIGN KEY (user_id) REFERENCES users (id);

