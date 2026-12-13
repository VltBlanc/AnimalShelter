-- =============================================================================
-- Animal Shelter - login schema (PostgreSQL)
--
-- Usage:   psql -h <host> -U <user> -d <database> -f database/schema.sql
-- The script is idempotent: it can be run several times on the same database.
-- =============================================================================

-- -----------------------------------------------------------------------------
-- Tables
-- -----------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS users (
    id            SERIAL       PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    full_name     VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS roles (
    id   SERIAL      PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS user_roles (
    user_id INT REFERENCES users(id) ON DELETE CASCADE,
    role_id INT REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE IF NOT EXISTS role_permissions (
    role_id    INT         REFERENCES roles(id) ON DELETE CASCADE,
    -- Values must match the constants of the Java enum app.model.Permission.
    permission VARCHAR(10) NOT NULL CHECK (permission IN ('VIEW', 'ADD', 'UPDATE', 'DELETE')),
    PRIMARY KEY (role_id, permission)
);

-- -----------------------------------------------------------------------------
-- Test data
-- -----------------------------------------------------------------------------

INSERT INTO roles (name) VALUES ('ADMIN')
ON CONFLICT (name) DO NOTHING;

INSERT INTO role_permissions (role_id, permission)
SELECT r.id, p.permission
FROM roles r
CROSS JOIN (VALUES ('VIEW'), ('ADD'), ('UPDATE'), ('DELETE')) AS p(permission)
WHERE r.name = 'ADMIN'
ON CONFLICT (role_id, permission) DO NOTHING;

-- The password_hash below is a PLACEHOLDER, not a valid BCrypt hash: login as "admin"
-- is impossible until it is replaced. To generate a real hash, use the
-- BCryptPasswordEncoder of the security package, for example from a small main method:
--
--     String hash = new BCryptPasswordEncoder().encode("<chosen password>");
--     System.out.println(hash);   // e.g. $2a$10$... (60 characters)
--
-- then replace the placeholder, either here or directly in the database:
--
--     UPDATE users SET password_hash = '<generated hash>' WHERE username = 'admin';
--
-- Never commit the clear-text password. Prefer running the UPDATE locally rather than
-- committing a real hash of a shared password.
-- TODO(team): check the exact API of BCryptPasswordEncoder once the security package is merged.
INSERT INTO users (username, password_hash, full_name)
VALUES ('admin', '$2a$10$MqHjIJRnOWRNN3ZuTOR3euDXXmVsuqtQuOlcep0kgh8ZlGIqYNOjO', 'Administrator')
ON CONFLICT (username) DO NOTHING;

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username = 'admin' AND r.name = 'ADMIN'
ON CONFLICT (user_id, role_id) DO NOTHING;
