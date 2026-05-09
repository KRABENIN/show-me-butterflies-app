-- V18: Add observation enrichment and verification fields
-- All fields are nullable for backward compatibility

-- Life stage of the observed butterfly
ALTER TABLE observations ADD COLUMN life_stage VARCHAR(20);
ALTER TABLE observations ADD CONSTRAINT observations_life_stage_check 
    CHECK (life_stage IS NULL OR life_stage IN ('EGG', 'LARVA', 'PUPA', 'ADULT', 'UNKNOWN'));

-- Sex of the observed butterfly (primarily for adults)
ALTER TABLE observations ADD COLUMN sex VARCHAR(20);
ALTER TABLE observations ADD CONSTRAINT observations_sex_check 
    CHECK (sex IS NULL OR sex IN ('MALE', 'FEMALE', 'UNKNOWN'));

-- Observed behavior (comma-separated for multiple behaviors)
ALTER TABLE observations ADD COLUMN behavior VARCHAR(255);

-- Host plant if observed (especially for larvae/eggs)
ALTER TABLE observations ADD COLUMN host_plant VARCHAR(255);

-- Microhabitat description
ALTER TABLE observations ADD COLUMN microhabitat VARCHAR(255);

-- Observer's confidence in identification
ALTER TABLE observations ADD COLUMN confidence VARCHAR(20);
ALTER TABLE observations ADD CONSTRAINT observations_confidence_check 
    CHECK (confidence IS NULL OR confidence IN ('LOW', 'MEDIUM', 'HIGH'));

-- Verification status for QA/QC workflow
ALTER TABLE observations ADD COLUMN verification_status VARCHAR(20) NOT NULL DEFAULT 'UNREVIEWED';
ALTER TABLE observations ADD CONSTRAINT observations_verification_status_check 
    CHECK (verification_status IN ('UNREVIEWED', 'VERIFIED', 'REJECTED', 'NEEDS_INFO'));

-- Who verified and when
ALTER TABLE observations ADD COLUMN verified_by_user_id UUID REFERENCES users(id) ON DELETE SET NULL;
ALTER TABLE observations ADD COLUMN verified_at TIMESTAMPTZ;

-- Verification notes from reviewer
ALTER TABLE observations ADD COLUMN verification_notes TEXT;

-- Create indexes for common queries
CREATE INDEX idx_observations_verification_status ON observations(verification_status);
CREATE INDEX idx_observations_verified_by ON observations(verified_by_user_id);
CREATE INDEX idx_observations_life_stage ON observations(life_stage);

-- Comments
COMMENT ON COLUMN observations.life_stage IS 'Life stage: EGG, LARVA, PUPA, ADULT, UNKNOWN';
COMMENT ON COLUMN observations.sex IS 'Sex: MALE, FEMALE, UNKNOWN';
COMMENT ON COLUMN observations.behavior IS 'Observed behaviors (nectaring, basking, flying, etc.)';
COMMENT ON COLUMN observations.host_plant IS 'Host plant species if observed';
COMMENT ON COLUMN observations.confidence IS 'ID confidence: LOW, MEDIUM, HIGH';
COMMENT ON COLUMN observations.verification_status IS 'QA status: UNREVIEWED, VERIFIED, REJECTED, NEEDS_INFO';
