-- V16: Add site_id to surveys table
ALTER TABLE surveys 
ADD COLUMN site_id UUID REFERENCES sites(id) ON DELETE SET NULL;

CREATE INDEX idx_surveys_site_id ON surveys(site_id);

COMMENT ON COLUMN surveys.site_id IS 'Optional reference to a predefined site location';
