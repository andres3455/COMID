
-- =====================================================
-- COMID - V1
-- Identity and access tables
-- PostgreSQL
-- =====================================================

-- 1. USERS
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone VARCHAR(30),
    profile_image_url TEXT,
    status VARCHAR(20) NOT NULL,
    language VARCHAR(5) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,

    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT uk_users_phone UNIQUE (phone)
);

-- 2. ROLES
CREATE TABLE roles (
    id SMALLSERIAL PRIMARY KEY,
    name VARCHAR(30) NOT NULL,
    description VARCHAR(255),

    CONSTRAINT uk_roles_name UNIQUE (name)
);

-- 3. USER_ROLES
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id SMALLINT NOT NULL,
    assigned_at TIMESTAMP NOT NULL,

    CONSTRAINT pk_user_roles
        PRIMARY KEY (user_id, role_id),

    CONSTRAINT fk_user_roles_user
        FOREIGN KEY (user_id)
        REFERENCES users (id),

    CONSTRAINT fk_user_roles_role
        FOREIGN KEY (role_id)
        REFERENCES roles (id)
);

-- 4. Initial roles
INSERT INTO roles (name, description)
VALUES
    ('BUYER', 'User who accesses buyer functionalities'),
    ('SELLER', 'User who manages food listings'),
    ('ADMIN', 'User with authorized administrative access');
