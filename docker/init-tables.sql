-- Use schema placeholder replaced by init-postgres.bat
SET search_path TO "__SCHEMA_NAME__";

-- Initialize payment_orders table for testing
CREATE TABLE IF NOT EXISTS payment_orders (
    payment_order_id VARCHAR(50) NOT NULL PRIMARY KEY,
    external_id VARCHAR(100) NOT NULL,
    debtor_iban VARCHAR(34) NOT NULL,
    creditor_iban VARCHAR(34) NOT NULL,
    amount NUMERIC(15, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    remittance_info VARCHAR(500),
    requested_execution_date DATE NOT NULL,
    status VARCHAR(50) NOT NULL,
    last_update TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_payment_orders_external_id ON payment_orders (external_id);
CREATE INDEX IF NOT EXISTS idx_payment_orders_status ON payment_orders (status);
CREATE INDEX IF NOT EXISTS idx_payment_orders_requested_execution_date ON payment_orders (requested_execution_date);
CREATE INDEX IF NOT EXISTS idx_payment_orders_created_at ON payment_orders (created_at);

-- Initialize idempotency_records table for idempotent request handling
CREATE TABLE IF NOT EXISTS idempotency_records (
    idempotency_key VARCHAR(255) NOT NULL PRIMARY KEY,
    payment_order_id VARCHAR(50) NOT NULL,
    request_hash VARCHAR(500) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_idempotency_records_expires_at ON idempotency_records (expires_at);
CREATE INDEX IF NOT EXISTS idx_idempotency_records_payment_order_id ON idempotency_records (payment_order_id);
