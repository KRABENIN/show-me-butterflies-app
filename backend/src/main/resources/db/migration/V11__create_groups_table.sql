-- V11: Create groups table for research organizations
-- Groups are organizational containers (e.g., "Missouri Master Naturalists")

CREATE TABLE IF NOT EXISTS groups (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(255) NOT NULL,
    description     TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by_user_id UUID REFERENCES users(id) ON DELETE SET NULL,

    CONSTRAINT groups_name_unique UNIQUE (name)
);

CREATE INDEX idx_groups_name ON groups(name);
CREATE INDEX idx_groups_created_by ON groups(created_by_user_id);

COMMENT ON TABLE groups IS 'Research organizations/groups that contain projects and members';
COMMENT ON COLUMN groups.name IS 'Display name of the group';
COMMENT ON COLUMN groups.created_by_user_id IS 'User who created the group (nullable if user deleted)';
