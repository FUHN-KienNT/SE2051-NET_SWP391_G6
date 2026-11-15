--------------------------------------------------------------------------------
-- SePay online payment orders
-- Run after learningmanagement.sql and checkout_registration_migration.sql.
-- This migration only creates payment records; it does not delete existing data.
--------------------------------------------------------------------------------

BEGIN;

CREATE TABLE IF NOT EXISTS payment_order
(
    payment_id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    registration_id         INT NOT NULL REFERENCES registration (registration_id)
                                      ON UPDATE CASCADE ON DELETE CASCADE,
    provider                VARCHAR(20) NOT NULL DEFAULT 'SEPAY'
                                      CHECK (provider = 'SEPAY'),
    invoice_number          VARCHAR(100) NOT NULL UNIQUE,
    amount                  NUMERIC(12, 2) NOT NULL CHECK (amount > 0),
    currency                CHAR(3) NOT NULL DEFAULT 'VND'
                                      CHECK (currency = 'VND'),
    status                  VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                                      CHECK (status IN ('PENDING', 'PAID', 'FAILED', 'CANCELLED')),
    provider_order_id       VARCHAR(100),
    provider_transaction_id VARCHAR(100) UNIQUE,
    created_at              TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at              TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_payment_order_one_pending_per_registration
    ON payment_order (registration_id)
    WHERE status = 'PENDING';

CREATE INDEX IF NOT EXISTS ix_payment_order_status_created
    ON payment_order (status, created_at DESC);

COMMENT ON TABLE payment_order IS
    'SePay checkout attempts; a registration becomes ACTIVE only after a verified SePay IPN.';

COMMIT;
