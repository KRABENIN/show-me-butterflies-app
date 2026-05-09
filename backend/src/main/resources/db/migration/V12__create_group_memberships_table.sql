-- V12: Create group_memberships table for user-group relationships with roles
-- Roles: ADMIN (full control), REVIEWER (verify + create), MEMBER (create only)

CREATE TABLE IF NOT EXISTS group_memberships (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    group_id        UUID NOT NULL REFERENCES groups(id) ON DELETE CASCADE,
    user_id         UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role            VARCHAR(20) NOT NULL DEFAULT 'MEMBER',
    joined_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    invited_by_user_id UUID REFERENCES users(id) ON DELETE SET NULL,

    -- Each user can only be in a group once
    CONSTRAINT group_memberships_unique UNIQUE (group_id, user_id),

    -- Role must be one of the valid values
    CONSTRAINT group_memberships_role_check CHECK (role IN ('ADMIN', 'REVIEWER', 'MEMBER'))
);

CREATE INDEX idx_group_memberships_group_id ON group_memberships(group_id);
CREATE INDEX idx_group_memberships_user_id ON group_memberships(user_id);
CREATE INDEX idx_group_memberships_role ON group_memberships(role);

COMMENT ON TABLE group_memberships IS 'Links users to groups with role-based permissions';
COMMENT ON COLUMN group_memberships.role IS 'ADMIN=full control, REVIEWER=verify+create, MEMBER=create only';
