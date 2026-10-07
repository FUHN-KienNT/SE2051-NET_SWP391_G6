-- Apply this migration to an existing LMS database.
-- For a fresh database, first run learningmanagement.sql, then this file.
CREATE TABLE IF NOT EXISTS email_verification_token
(
    token_hash CHAR(64) PRIMARY KEY,
    user_id    INT         NOT NULL REFERENCES "user" (user_id) ON DELETE CASCADE,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    used_at    TIMESTAMPTZ
);

CREATE INDEX IF NOT EXISTS ix_email_verification_token_user_created
    ON email_verification_token (user_id, created_at DESC);
