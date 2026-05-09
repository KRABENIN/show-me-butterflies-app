-- Convert butterfly_families.id from SERIAL (int4) to BIGSERIAL (int8)
-- First, update the foreign key in species table
ALTER TABLE species DROP CONSTRAINT IF EXISTS species_family_id_fkey;

-- Change the column type
ALTER TABLE butterfly_families ALTER COLUMN id TYPE BIGINT;

-- Ensure sequence exists and is linked
DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_sequences WHERE sequencename = 'butterfly_families_id_seq') THEN
    CREATE SEQUENCE butterfly_families_id_seq OWNED BY butterfly_families.id;
    PERFORM setval('butterfly_families_id_seq', COALESCE((SELECT MAX(id) FROM butterfly_families), 1));
  END IF;
END$$;

ALTER TABLE butterfly_families ALTER COLUMN id SET DEFAULT nextval('butterfly_families_id_seq');

-- Update species.family_id to BIGINT to match
ALTER TABLE species ALTER COLUMN family_id TYPE BIGINT;

-- Re-add the foreign key
ALTER TABLE species ADD CONSTRAINT species_family_id_fkey 
  FOREIGN KEY (family_id) REFERENCES butterfly_families(id) ON UPDATE RESTRICT ON DELETE RESTRICT;
