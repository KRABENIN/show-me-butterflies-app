-- UUIDs for primary keys
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- Optional enum for conservation status (keeps values consistent)
DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'conservation_status') THEN
    CREATE TYPE conservation_status AS ENUM
      ('Stable','Uncommon','Rare','Very Rare','Extirpated','Immigrant');
  END IF;
END$$;

-- Families lookup
CREATE TABLE IF NOT EXISTS butterfly_families (
    id           SERIAL PRIMARY KEY,
    family_name  VARCHAR(100) NOT NULL UNIQUE,
    common_name  VARCHAR(100),
    description  TEXT
);

-- Species master table (joined to families)
CREATE TABLE IF NOT EXISTS species (
    id                               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    scientific_name                  TEXT        NOT NULL UNIQUE,
    common_name                      TEXT        NOT NULL,
    family_id                        INT         NOT NULL REFERENCES butterfly_families(id)
                                               ON UPDATE RESTRICT ON DELETE RESTRICT,
    conservation_status              conservation_status,  -- nullable if unknown
    is_species_of_greatest_concern   BOOLEAN     NOT NULL DEFAULT FALSE,
    wingspan_min_mm                  SMALLINT,
    wingspan_max_mm                  SMALLINT,
    flight_period_start              SMALLINT,   -- month 1..12
    flight_period_end                SMALLINT,   -- month 1..12
    broods_per_year                  SMALLINT,
    field_identification_notes       TEXT,
    habitat_notes                    TEXT,
    created_at                       TIMESTAMPTZ NOT NULL DEFAULT now(),

    CHECK (flight_period_start BETWEEN 1 AND 12 OR flight_period_start IS NULL),
    CHECK (flight_period_end   BETWEEN 1 AND 12 OR flight_period_end   IS NULL)
);

-- Helpful indexes
CREATE INDEX IF NOT EXISTS idx_species_family_id        ON species(family_id);
CREATE INDEX IF NOT EXISTS idx_species_scientific_name  ON species(scientific_name);