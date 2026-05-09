-- V25: Restore survey_participants join table
-- This table is required by the SurveyParticipant JPA entity.
-- Safe additive migration after schema version 24.

CREATE TABLE IF NOT EXISTS survey_participants (
    survey_id   UUID NOT NULL,
    user_id     UUID NOT NULL,
    added_at    TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT pk_survey_participants
        PRIMARY KEY (survey_id, user_id),

    CONSTRAINT fk_survey_participants_survey
        FOREIGN KEY (survey_id)
        REFERENCES surveys(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_survey_participants_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_survey_participants_survey_id
    ON survey_participants(survey_id);

CREATE INDEX IF NOT EXISTS idx_survey_participants_user_id
    ON survey_participants(user_id);

COMMENT ON TABLE survey_participants IS
    'Join table linking users who participated in a survey';

COMMENT ON COLUMN survey_participants.survey_id IS
    'Survey the user participated in';

COMMENT ON COLUMN survey_participants.user_id IS
    'User who participated in the survey';

COMMENT ON COLUMN survey_participants.added_at IS
    'Timestamp when participant was attached to survey';
