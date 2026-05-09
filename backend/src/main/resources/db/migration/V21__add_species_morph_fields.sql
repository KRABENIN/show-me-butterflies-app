-- V21: Add species morph/placeholder support required by V24 morph seed data.
-- Safe for an existing schema at version 20.

ALTER TABLE species
    ADD COLUMN IF NOT EXISTS is_morph BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS is_placeholder BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS parent_species_id UUID NULL,
    ADD COLUMN IF NOT EXISTS morph_type VARCHAR(32) NULL;

-- Self-referencing FK so a morph can point to its parent/base species.
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.table_constraints
        WHERE constraint_name = 'fk_species_parent_species'
          AND table_name = 'species'
    ) THEN
        ALTER TABLE species
            ADD CONSTRAINT fk_species_parent_species
            FOREIGN KEY (parent_species_id)
            REFERENCES species(id)
            ON DELETE SET NULL;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_species_parent_species_id
    ON species(parent_species_id);

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.table_constraints
        WHERE constraint_name = 'chk_species_morph_type'
          AND table_name = 'species'
    ) THEN
        ALTER TABLE species
            ADD CONSTRAINT chk_species_morph_type
            CHECK (
                morph_type IS NULL OR
                morph_type IN ('color', 'seasonal', 'sexual', 'subspecies')
            );
    END IF;
END $$;
