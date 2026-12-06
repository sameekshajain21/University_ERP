-- Drop table and types if they exist to ensure a clean creation
DROP TABLE IF EXISTS users_auth;
DROP TYPE IF EXISTS user_role;
DROP TYPE IF EXISTS user_status;

-- Create ENUM types for PostgreSQL
CREATE TYPE user_role AS ENUM ('Student', 'Instructor', 'Admin');
CREATE TYPE user_status AS ENUM ('ACTIVE', 'LOCKED', 'DISABLED');

-- Create the users_auth table
CREATE TABLE users_auth (
    user_id SERIAL PRIMARY KEY,
    username VARCHAR(128) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role user_role NOT NULL,
    status user_status NOT NULL DEFAULT 'ACTIVE',
    last_login TIMESTAMP
);

-- Verify creation
SELECT * FROM users_auth;