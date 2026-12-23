-- V1: Identity and Access Foundation

CREATE TABLE users (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                       full_name VARCHAR(150),

                       email VARCHAR(255),
                       phone_number VARCHAR(20),

                       email_verified_at TIMESTAMPTZ,
                       phone_verified_at TIMESTAMPTZ,

                       account_status VARCHAR(20) NOT NULL
                                           DEFAULT 'PENDING_VERIFICATION',

                       created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                       CONSTRAINT chk_users_contact
                           CHECK (email IS NOT NULL OR phone_number IS NOT NULL),

                       CONSTRAINT chk_users_account_status
                           CHECK (
                               account_status IN (
                                                  'PENDING_VERIFICATION',
                                                  'ACTIVE',
                                                  'SUSPENDED',
                                                  'DELETED'
                                   )
                               )
);

-- Email uniqueness, ignoring letter case.
CREATE UNIQUE INDEX uq_users_email
    ON users (LOWER(email))
    WHERE email IS NOT NULL;

-- Phone number uniqueness.
CREATE UNIQUE INDEX uq_users_phone_number
    ON users (phone_number)
    WHERE phone_number IS NOT NULL;


CREATE TABLE roles (
                       id SMALLINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

                       role_name VARCHAR(30) NOT NULL UNIQUE,

                       description VARCHAR(255)
);


CREATE TABLE user_roles (
                            user_id UUID NOT NULL,
                            role_id SMALLINT NOT NULL,

                            assigned_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                            PRIMARY KEY (user_id, role_id),

                            CONSTRAINT fk_user_roles_user
                                FOREIGN KEY (user_id)
                                    REFERENCES users(id)
                                    ON DELETE RESTRICT,

                            CONSTRAINT fk_user_roles_role
                                FOREIGN KEY (role_id)
                                    REFERENCES roles(id)
                                    ON DELETE RESTRICT
);


INSERT INTO roles (role_name, description)
VALUES
    ('TENANT', 'Searches for rental accommodation'),
    ('PROPERTY_OWNER', 'Owns and lists rental properties'),
    ('PROPERTY_MANAGER', 'Manages properties with authorization'),
    ('CARETAKER', 'Handles authorized property assistance'),
    ('ADMIN', 'Platform administration and moderation');
