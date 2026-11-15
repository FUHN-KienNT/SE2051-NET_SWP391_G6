-- Adds the account creation date used by the user profile screen.
-- Run after learningmanagement.sql (email_verification_token and registration tables).
BEGIN;

ALTER TABLE "user"
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ;

ALTER TABLE "user"
    ALTER COLUMN created_at SET DEFAULT CURRENT_TIMESTAMP;

-- Recover a best-known historical date where the old schema has no account date.
-- Keep NULL for legacy accounts with no timestamped verification or registration record.
UPDATE "user" u
SET created_at = COALESCE(
        (SELECT MIN(t.created_at)
         FROM email_verification_token t
         WHERE t.user_id = u.user_id),
        (SELECT MIN(r.enrolled_at)::TIMESTAMPTZ
         FROM registration r
         WHERE r.user_id = u.user_id)
    )
WHERE u.created_at IS NULL
  AND (
      EXISTS (SELECT 1 FROM email_verification_token t WHERE t.user_id = u.user_id)
      OR EXISTS (SELECT 1 FROM registration r WHERE r.user_id = u.user_id)
  );

COMMIT;
