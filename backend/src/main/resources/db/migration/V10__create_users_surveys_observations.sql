-- V10: Create users, surveys, and observations tables for MVP 0.2 Field Logging Loop
-- Requires pgcrypto for gen_random_uuid() - already enabled in V1

-- ============================================
-- USERS (minimal for MVP auth/ownership)
-- ============================================
CREATE TABLE IF NOT EXISTS users (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email           VARCHAR(255) NOT NULL,
    password_hash   VARCHAR(255) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT users_email_unique UNIQUE (email)
);

CREATE INDEX idx_users_email ON users(email);

-- ============================================
-- SURVEYS (field survey sessions)
-- ============================================
CREATE TABLE IF NOT EXISTS surveys (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    client_uuid     VARCHAR(36) NOT NULL,           -- Client-generated UUID for offline sync
    user_id         UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    started_at      TIMESTAMPTZ NOT NULL,
    ended_at        TIMESTAMPTZ,                    -- NULL = survey still open
    lat             DECIMAL(10, 8),                 -- Nullable for MVP if GPS not available
    lng             DECIMAL(11, 8),
    location_name   VARCHAR(255),
    notes           TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),

    -- Dedupe constraint: same user cannot have duplicate client_uuid
    CONSTRAINT surveys_user_client_uuid_unique UNIQUE (user_id, client_uuid)
);

-- Indexes for FK and common queries
CREATE INDEX idx_surveys_user_id ON surveys(user_id);
CREATE INDEX idx_surveys_started_at ON surveys(started_at DESC);

-- ============================================
-- OBSERVATIONS (species sightings within a survey)
-- ============================================
CREATE TABLE IF NOT EXISTS observations (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    client_uuid     VARCHAR(36) NOT NULL,           -- Client-generated UUID for offline sync
    survey_id       UUID NOT NULL REFERENCES surveys(id) ON DELETE CASCADE,
    species_id      UUID NOT NULL REFERENCES species(id) ON DELETE RESTRICT,
    count           INTEGER NOT NULL DEFAULT 1,
    notes           TEXT,
    observed_at     TIMESTAMPTZ NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),

    -- Dedupe constraint: same survey cannot have duplicate client_uuid
    CONSTRAINT observations_survey_client_uuid_unique UNIQUE (survey_id, client_uuid),

    -- Count must be at least 1
    CONSTRAINT observations_count_positive CHECK (count >= 1)
);

-- Indexes for FK columns
CREATE INDEX idx_observations_survey_id ON observations(survey_id);
CREATE INDEX idx_observations_species_id ON observations(species_id);
CREATE INDEX idx_observations_observed_at ON observations(observed_at DESC);
