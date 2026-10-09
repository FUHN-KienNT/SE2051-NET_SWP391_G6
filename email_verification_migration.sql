-- Apply this migration to an existing LMS database.
-- For a fresh database, first run learningmanagement.sql, then this file.
CREATE TABLE IF NOT EXISTS email_verification_token
(
    token_hash CHAR(64) PRIMARY KEY,
    user_id    INT         NOT NULL REFERENCES "user" (user_id) ON DELETE CASCADE,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    used_at    TIMESTAMPTZ,
    failed_attempts SMALLINT NOT NULL DEFAULT 0
);

ALTER TABLE email_verification_token
    ADD COLUMN IF NOT EXISTS failed_attempts SMALLINT NOT NULL DEFAULT 0;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'ck_email_verification_attempts'
          AND conrelid = 'email_verification_token'::regclass
    ) THEN
        ALTER TABLE email_verification_token
            ADD CONSTRAINT ck_email_verification_attempts
            CHECK (failed_attempts BETWEEN 0 AND 5);
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS ix_email_verification_token_user_created
    ON email_verification_token (user_id, created_at DESC);
