-- Convert wingspan columns to INTEGER
ALTER TABLE species ALTER COLUMN wingspan_min_mm TYPE INTEGER;
ALTER TABLE species ALTER COLUMN wingspan_max_mm TYPE INTEGER;
