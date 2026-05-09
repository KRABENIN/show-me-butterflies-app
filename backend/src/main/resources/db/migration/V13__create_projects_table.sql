-- V13: Create projects table for research initiatives within groups
-- Projects define specific research efforts (e.g., "2026 Spring Butterfly Survey")

CREATE TABLE IF NOT EXISTS projects (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    group_id        UUID NOT NULL REFERENCES groups(id) ON DELETE CASCADE,
    name            VARCHAR(255) NOT NULL,
    description     TEXT,
    protocol_notes  TEXT,           -- Instructions for surveyors
    start_date      DATE,           -- Optional project date range
    end_date        DATE,
    is_active       BOOLEAN NOT NULL DEFAULT true,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by_user_id UUID REFERENCES users(id) ON DELETE SET NULL,

    -- Project names must be unique within a group
    CONSTRAINT projects_group_name_unique UNIQUE (group_id, name)
);

CREATE INDEX idx_projects_group_id ON projects(group_id);
CREATE INDEX idx_projects_is_active ON projects(is_active);
CREATE INDEX idx_projects_created_by ON projects(created_by_user_id);

COMMENT ON TABLE projects IS 'Research initiatives within a group';
COMMENT ON COLUMN projects.protocol_notes IS 'Survey protocol instructions for participants';
COMMENT ON COLUMN projects.is_active IS 'Whether project is accepting new surveys';
