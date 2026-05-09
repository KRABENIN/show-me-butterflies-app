-- V19: Create observation_flags table for QA/QC workflow
-- Allows reviewers to flag observations with issues

CREATE TABLE IF NOT EXISTS observation_flags (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    observation_id  UUID NOT NULL REFERENCES observations(id) ON DELETE CASCADE,
    flagged_by_user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    reason          VARCHAR(50) NOT NULL,
    note            TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    resolved_at     TIMESTAMPTZ,
    resolved_by_user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    resolution_note TEXT,

    CONSTRAINT observation_flags_reason_check 
        CHECK (reason IN ('WRONG_SPECIES', 'WRONG_COUNT', 'DUPLICATE', 'LOCATION_ERROR', 
                          'DATE_ERROR', 'PHOTO_REQUIRED', 'NEEDS_REVIEW', 'OTHER'))
);

CREATE INDEX idx_observation_flags_observation_id ON observation_flags(observation_id);
CREATE INDEX idx_observation_flags_flagged_by ON observation_flags(flagged_by_user_id);
CREATE INDEX idx_observation_flags_unresolved ON observation_flags(observation_id) WHERE resolved_at IS NULL;

COMMENT ON TABLE observation_flags IS 'QA/QC flags on observations requiring attention';
COMMENT ON COLUMN observation_flags.reason IS 'Flag reason: WRONG_SPECIES, WRONG_COUNT, DUPLICATE, LOCATION_ERROR, DATE_ERROR, PHOTO_REQUIRED, NEEDS_REVIEW, OTHER';
