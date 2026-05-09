-- flyway:executeInTransaction=false

-- Add any extra labels your data uses beyond the original six
ALTER TYPE conservation_status ADD VALUE IF NOT EXISTS 'Special Concern';
ALTER TYPE conservation_status ADD VALUE IF NOT EXISTS 'Threatened';
ALTER TYPE conservation_status ADD VALUE IF NOT EXISTS 'Endangered';