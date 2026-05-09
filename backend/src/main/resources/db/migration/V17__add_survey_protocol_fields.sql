-- V17: Add survey protocol fields for research metadata
-- All fields are nullable for backward compatibility with existing personal surveys

-- Project association (required for research mode, null for personal surveys)
ALTER TABLE surveys 
ADD COLUMN project_id UUID REFERENCES projects(id) ON DELETE SET NULL;

CREATE INDEX idx_surveys_project_id ON surveys(project_id);

-- Protocol fields (effort measurement)
ALTER TABLE surveys ADD COLUMN observers_count INTEGER;
ALTER TABLE surveys ADD COLUMN duration_minutes INTEGER;
ALTER TABLE surveys ADD COLUMN distance_meters INTEGER;
ALTER TABLE surveys ADD COLUMN area_sq_meters INTEGER;

-- Weather conditions at time of survey
ALTER TABLE surveys ADD COLUMN temp_f DECIMAL(5, 2);
ALTER TABLE surveys ADD COLUMN wind_mph DECIMAL(5, 2);
ALTER TABLE surveys ADD COLUMN cloud_cover_pct INTEGER;

-- Habitat classification
ALTER TABLE surveys ADD COLUMN habitat_type VARCHAR(100);

-- Check constraints
ALTER TABLE surveys ADD CONSTRAINT surveys_observers_count_positive 
    CHECK (observers_count IS NULL OR observers_count >= 1);

ALTER TABLE surveys ADD CONSTRAINT surveys_duration_minutes_positive 
    CHECK (duration_minutes IS NULL OR duration_minutes >= 0);

ALTER TABLE surveys ADD CONSTRAINT surveys_distance_meters_positive 
    CHECK (distance_meters IS NULL OR distance_meters >= 0);

ALTER TABLE surveys ADD CONSTRAINT surveys_area_sq_meters_positive 
    CHECK (area_sq_meters IS NULL OR area_sq_meters >= 0);

ALTER TABLE surveys ADD CONSTRAINT surveys_cloud_cover_range 
    CHECK (cloud_cover_pct IS NULL OR (cloud_cover_pct >= 0 AND cloud_cover_pct <= 100));

COMMENT ON COLUMN surveys.project_id IS 'Research project (NULL for personal surveys)';
COMMENT ON COLUMN surveys.observers_count IS 'Number of observers';
COMMENT ON COLUMN surveys.duration_minutes IS 'Survey duration in minutes';
COMMENT ON COLUMN surveys.distance_meters IS 'Transect distance in meters';
COMMENT ON COLUMN surveys.area_sq_meters IS 'Area search coverage in sq meters';
COMMENT ON COLUMN surveys.temp_f IS 'Temperature (Fahrenheit)';
COMMENT ON COLUMN surveys.wind_mph IS 'Wind speed (MPH)';
COMMENT ON COLUMN surveys.cloud_cover_pct IS 'Cloud cover (0-100%)';
COMMENT ON COLUMN surveys.habitat_type IS 'Primary habitat type';
