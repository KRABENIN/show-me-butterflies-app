-- V15: Create sites table for survey locations
-- Sites are reusable locations within a group that can be assigned to surveys

CREATE TABLE IF NOT EXISTS sites (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    group_id        UUID NOT NULL REFERENCES groups(id) ON DELETE CASCADE,
    name            VARCHAR(255) NOT NULL,
    description     TEXT,
    lat             DECIMAL(10, 8),
    lng             DECIMAL(11, 8),
    county          VARCHAR(100),
    habitat_type    VARCHAR(100),
    access_notes    TEXT,
    is_active       BOOLEAN NOT NULL DEFAULT true,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by_user_id UUID REFERENCES users(id) ON DELETE SET NULL,

    CONSTRAINT sites_group_name_unique UNIQUE (group_id, name)
);

CREATE INDEX idx_sites_group_id ON sites(group_id);
CREATE INDEX idx_sites_is_active ON sites(is_active);
CREATE INDEX idx_sites_county ON sites(county);
CREATE INDEX idx_sites_created_by ON sites(created_by_user_id);

COMMENT ON TABLE sites IS 'Reusable survey locations within a group';
