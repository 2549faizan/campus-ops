CREATE TABLE users (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    college_id uuid,
    email varchar(255) NOT NULL UNIQUE,
    phone varchar(32),
    password_hash varchar(255) NOT NULL,
    account_status varchar(32) NOT NULL,
    active_role_code varchar(64),
    last_login_at timestamptz,
    created_at timestamptz NOT NULL,
    created_by uuid,
    updated_at timestamptz,
    updated_by uuid,
    is_deleted boolean NOT NULL DEFAULT false,
    deleted_at timestamptz,
    deleted_by uuid
);

CREATE TABLE roles (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    role_name varchar(120) NOT NULL,
    role_code varchar(64) NOT NULL UNIQUE,
    status varchar(32) NOT NULL,
    created_at timestamptz NOT NULL,
    created_by uuid,
    updated_at timestamptz,
    updated_by uuid,
    is_deleted boolean NOT NULL DEFAULT false,
    deleted_at timestamptz,
    deleted_by uuid
);

CREATE TABLE permissions (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    permission_code varchar(120) NOT NULL UNIQUE,
    module_name varchar(80) NOT NULL,
    description varchar(255),
    created_at timestamptz NOT NULL,
    created_by uuid,
    updated_at timestamptz,
    updated_by uuid,
    is_deleted boolean NOT NULL DEFAULT false,
    deleted_at timestamptz,
    deleted_by uuid
);

CREATE TABLE role_permissions (
    role_id uuid NOT NULL REFERENCES roles(id),
    permission_id uuid NOT NULL REFERENCES permissions(id),
    PRIMARY KEY (role_id, permission_id)
);

CREATE TABLE user_role_assignments (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL REFERENCES users(id),
    role_id uuid NOT NULL REFERENCES roles(id),
    assigned_by uuid,
    assigned_at timestamptz NOT NULL,
    status varchar(32) NOT NULL,
    created_at timestamptz NOT NULL,
    created_by uuid,
    updated_at timestamptz,
    updated_by uuid,
    is_deleted boolean NOT NULL DEFAULT false,
    deleted_at timestamptz,
    deleted_by uuid,
    CONSTRAINT uq_user_role UNIQUE (user_id, role_id)
);

CREATE TABLE user_sessions (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL REFERENCES users(id),
    refresh_token_hash varchar(255) NOT NULL UNIQUE,
    device_label varchar(160),
    ip_address varchar(64),
    expires_at timestamptz NOT NULL,
    revoked_at timestamptz,
    created_at timestamptz NOT NULL,
    created_by uuid,
    updated_at timestamptz,
    updated_by uuid,
    is_deleted boolean NOT NULL DEFAULT false,
    deleted_at timestamptz,
    deleted_by uuid
);

CREATE INDEX idx_users_college_id ON users(college_id);
CREATE INDEX idx_users_account_status ON users(account_status);
CREATE INDEX idx_user_role_assignments_user_id ON user_role_assignments(user_id);
CREATE INDEX idx_user_role_assignments_role_id ON user_role_assignments(role_id);
CREATE INDEX idx_user_sessions_user_id ON user_sessions(user_id);
CREATE INDEX idx_user_sessions_expires_at ON user_sessions(expires_at);

INSERT INTO roles (id, role_name, role_code, status, created_at, updated_at, is_deleted)
VALUES
    (gen_random_uuid(), 'Super Admin', 'SUPER_ADMIN', 'ACTIVE', now(), now(), false),
    (gen_random_uuid(), 'Dean', 'DEAN', 'ACTIVE', now(), now(), false),
    (gen_random_uuid(), 'Head of Department', 'HOD', 'ACTIVE', now(), now(), false),
    (gen_random_uuid(), 'Teacher', 'TEACHER', 'ACTIVE', now(), now(), false),
    (gen_random_uuid(), 'Student', 'STUDENT', 'ACTIVE', now(), now(), false),
    (gen_random_uuid(), 'Placement Head', 'PLACEMENT_HEAD', 'ACTIVE', now(), now(), false);
