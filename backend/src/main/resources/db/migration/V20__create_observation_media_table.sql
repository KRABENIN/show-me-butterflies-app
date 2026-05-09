-- V20: Create observation_media table for photo attachments
-- Supports offline-first with clientUuid for idempotent uploads

CREATE TABLE IF NOT EXISTS observation_media (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    client_uuid     VARCHAR(36) NOT NULL,
    observation_id  UUID NOT NULL REFERENCES observations(id) ON DELETE CASCADE,
    file_name       VARCHAR(255) NOT NULL,
    original_name   VARCHAR(255),
    mime_type       VARCHAR(100) NOT NULL,
    size_bytes      BIGINT,
    storage_path    VARCHAR(500) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by_user_id UUID REFERENCES users(id) ON DELETE SET NULL,

    -- Dedupe constraint: same observation cannot have duplicate client_uuid
    CONSTRAINT observation_media_obs_client_uuid_unique UNIQUE (observation_id, client_uuid)
);

CREATE INDEX idx_observation_media_observation_id ON observation_media(observation_id);
CREATE INDEX idx_observation_media_created_by ON observation_media(created_by_user_id);
CREATE INDEX idx_observation_media_created_at ON observation_media(created_at DESC);

COMMENT ON TABLE observation_media IS 'Photo attachments for observations';
COMMENT ON COLUMN observation_media.client_uuid IS 'Client-generated UUID for offline sync idempotency';
COMMENT ON COLUMN observation_media.storage_path IS 'Relative path to file in upload directory';
