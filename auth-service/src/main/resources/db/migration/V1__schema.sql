-- db/migration/V1__schema.sql

CREATE SCHEMA IF NOT EXISTS auth;
CREATE SCHEMA IF NOT EXISTS crm;

-- ─────────── auth: owned by auth-service + authz-service ───────────

CREATE TABLE auth.users (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email         TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    failed_count  INT NOT NULL DEFAULT 0,
    locked_until  TIMESTAMPTZ,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE auth.roles (
    id   SERIAL PRIMARY KEY,
    name TEXT NOT NULL UNIQUE
);

CREATE TABLE auth.permissions (
    id   SERIAL PRIMARY KEY,
    name TEXT NOT NULL UNIQUE          -- lead:read, lead:delete, rbac:manage
);

CREATE TABLE auth.user_roles (
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    role_id INT  NOT NULL REFERENCES auth.roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE auth.role_permissions (
    role_id       INT NOT NULL REFERENCES auth.roles(id) ON DELETE CASCADE,
    permission_id INT NOT NULL REFERENCES auth.permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

-- ─────────── crm: owned by thriveq-lead-management-api ───────────

CREATE TABLE crm.leads (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name       TEXT NOT NULL,
    company    TEXT,
    email      TEXT,
    stage      TEXT NOT NULL DEFAULT 'NEW',
    owner_id   UUID,          -- deliberately NOT a FK across schemas
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);


CREATE TABLE crm.comments (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    lead_id    UUID NOT NULL REFERENCES crm.leads(id) ON DELETE CASCADE,
    author_id  UUID NOT NULL,          -- deliberately NOT a FK across schemas
    content    TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE crm.lead_activities (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id    UUID NOT NULL,
    lead_id     UUID NOT NULL REFERENCES crm.leads(id) ON DELETE CASCADE,
    author_id   UUID NOT NULL,          -- deliberately NOT a FK across schemas
    changes     JSONB NOT NULL DEFAULT '{}'::JSONB,
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE crm.outbox (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    payload       JSONB NOT NULL,
    aggregateid   UUID NOT NULL,
    aggregatetype TEXT NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ─────────── crm: owned by notification services ───────────

CREATE TABLE crm.notification_templates (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name            TEXT NOT NULL,
    current_version INT NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE crm.notifications_template_versions (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    template_id UUID NOT NULL references crm.notification_templates(id) ON DELETE CASCADE,
    version     INT NOT NULL,
    channel     JSONB NOT NULL,
    content     JSONB NOT NULL,
    variables   TEXT[] NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_notifications_template_versions_template_version UNIQUE (template_id, version)
);

CREATE TABLE crm.notification_user_preferences (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    client_id        UUID NOT NULL,
    external_user_id TEXT NOT NULL,
    preferences      JSONB NOT NULL,
    updated_at       TIMESTAMPTZ NOT NULL
);

CREATE TABLE crm.notifications (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    client_id        UUID NOT NULL,
    external_user_id TEXT NOT NULL,
    template_id      UUID NOT NULL,
    channel          JSONB NOT NULL,
    payload          JSONB NOT NULL,
    status           TEXT NOT NULL,
    priority         TEXT NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE crm.notification_outbox (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    payload       JSONB NOT NULL,
    aggregateid   UUID NOT NULL,
    aggregatetype TEXT NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);