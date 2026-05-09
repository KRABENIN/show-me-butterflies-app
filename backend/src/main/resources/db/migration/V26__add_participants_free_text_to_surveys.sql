ALTER TABLE surveys
ADD COLUMN IF NOT EXISTS participants_free_text TEXT;

COMMENT ON COLUMN surveys.participants_free_text IS
'Free-text participant names/notes entered by the user for the survey.';
