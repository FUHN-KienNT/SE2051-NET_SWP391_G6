BEGIN;

ALTER TABLE "user"
    ADD COLUMN IF NOT EXISTS google_sub VARCHAR(255),
    ADD COLUMN IF NOT EXISTS google_password_email_sent BOOLEAN NOT NULL DEFAULT FALSE;

CREATE UNIQUE INDEX IF NOT EXISTS uq_user_google_sub
    ON "user" (google_sub)
    WHERE google_sub IS NOT NULL;

COMMIT;
