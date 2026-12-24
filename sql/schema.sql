-- PayCore PostgreSQL Schema (v1)
-- All monetary amounts are stored as exact integer paise (BIGINT).

CREATE TABLE IF NOT EXISTS accounts (
    id             BIGSERIAL PRIMARY KEY,
    owner_name     TEXT NOT NULL,
    currency       TEXT NOT NULL CHECK (currency IN ('INR', 'USD')),
    balance_paise  BIGINT NOT NULL CHECK (balance_paise >= 0),
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS payments (
    id              BIGSERIAL PRIMARY KEY,
    idempotency_key TEXT NOT NULL UNIQUE,
    request_fingerprint TEXT NOT NULL DEFAULT '',
    from_account_id BIGINT NOT NULL REFERENCES accounts(id),
    to_account_id   BIGINT NOT NULL REFERENCES accounts(id),
    amount_paise    BIGINT NOT NULL CHECK (amount_paise > 0),
    currency        TEXT NOT NULL CHECK (currency IN ('INR', 'USD')),
    status          TEXT NOT NULL CHECK (status IN ('CREATED','AUTHORIZED','CAPTURED','SETTLED','FAILED','REFUNDED')),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CHECK (from_account_id <> to_account_id)
);

CREATE TABLE IF NOT EXISTS ledger_entries (
    id            BIGSERIAL PRIMARY KEY,
    payment_id    BIGINT NOT NULL REFERENCES payments(id),
    account_id    BIGINT NOT NULL REFERENCES accounts(id),
    entry_type    TEXT NOT NULL CHECK (entry_type IN ('DEBIT', 'CREDIT')),
    amount_paise  BIGINT NOT NULL CHECK (amount_paise > 0),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS processed_events (
    event_id     TEXT PRIMARY KEY,
    payment_id   BIGINT REFERENCES payments(id),
    processed_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- B-Tree index for fast account ledger history lookups (replaces full-table Seq Scan)
CREATE INDEX IF NOT EXISTS idx_ledger_account_created
    ON ledger_entries (account_id, created_at DESC);
