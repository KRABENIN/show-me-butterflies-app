-- Convert SMALLINT columns to INTEGER for JPA compatibility
ALTER TABLE species ALTER COLUMN flight_period_start TYPE INTEGER;
ALTER TABLE species ALTER COLUMN flight_period_end TYPE INTEGER;
ALTER TABLE species ALTER COLUMN broods_per_year TYPE INTEGER;
