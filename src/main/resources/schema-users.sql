-- ============================================================
-- ReparaYa — Schema: users
-- Ejecutar antes de levantar user-service
-- ============================================================

CREATE SCHEMA IF NOT EXISTS users;

CREATE TYPE users.rol_enum AS ENUM (
    'ROLE_AUTORIDAD', 'ROLE_SUPERVISOR', 'ROLE_EMPRESA', 'ROLE_ADMIN'
);

CREATE TYPE users.usuario_estado_enum AS ENUM (
    'ACTIVO', 'INACTIVO', 'SUSPENDIDO'
);

CREATE TABLE IF NOT EXISTS users.usuario (
    id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre          VARCHAR(200) NOT NULL,
    email           VARCHAR(255) NOT NULL,
    keycloak_id     VARCHAR(255) NOT NULL,
    rol             users.rol_enum NOT NULL,
    estado          users.usuario_estado_enum NOT NULL DEFAULT 'ACTIVO',
    fecha_creacion  TIMESTAMP   NOT NULL DEFAULT NOW(),
    ultimo_acceso   TIMESTAMP,

    CONSTRAINT uk_usuario_email       UNIQUE (email),
    CONSTRAINT uk_usuario_keycloak_id UNIQUE (keycloak_id)
);

CREATE INDEX IF NOT EXISTS idx_usuario_rol    ON users.usuario(rol);
CREATE INDEX IF NOT EXISTS idx_usuario_estado ON users.usuario(estado);

-- Seeds para desarrollo
INSERT INTO users.usuario (id, nombre, email, keycloak_id, rol, estado)
VALUES
    (gen_random_uuid(), 'María Aldana',   'autoridad1@reparaya.pe',  'kc-autoridad1',  'ROLE_AUTORIDAD',  'ACTIVO'),
    (gen_random_uuid(), 'José Sánchez',   'supervisor1@reparaya.pe', 'kc-supervisor1', 'ROLE_SUPERVISOR', 'ACTIVO'),
    (gen_random_uuid(), 'Roberto Torres', 'empresa1@reparaya.pe',    'kc-empresa1',    'ROLE_EMPRESA',    'ACTIVO'),
    (gen_random_uuid(), 'Admin Sistema',  'admin@reparaya.pe',       'kc-admin',       'ROLE_ADMIN',      'ACTIVO')
ON CONFLICT DO NOTHING;
