CREATE TABLE IF NOT EXISTS customers (
    id BIGSERIAL PRIMARY KEY,
    national_id VARCHAR(11) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS accounts (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL REFERENCES customers(id),
    iban VARCHAR(26) NOT NULL UNIQUE,
    currency VARCHAR(3) NOT NULL CHECK (currency IN ('TRY', 'USD', 'EUR')),
    balance NUMERIC(19, 4) NOT NULL DEFAULT 0.0000 CHECK (balance >= 0),
    status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS transactions (
    id BIGSERIAL PRIMARY KEY,
    reference_code VARCHAR(36) NOT NULL UNIQUE,
    source_account_id BIGINT REFERENCES accounts(id),
    target_account_id BIGINT REFERENCES accounts(id),
    transaction_type VARCHAR(15) NOT NULL CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER')),
    amount NUMERIC(19, 4) NOT NULL CHECK (amount > 0),
    currency VARCHAR(3) NOT NULL CHECK (currency IN ('TRY', 'USD', 'EUR')),
    description VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_different_accounts CHECK (
        source_account_id IS NULL OR target_account_id IS NULL OR source_account_id <> target_account_id
    ),
    CONSTRAINT chk_transaction_type_accounts CHECK (
        (transaction_type = 'DEPOSIT' AND source_account_id IS NULL AND target_account_id IS NOT NULL) OR
        (transaction_type = 'WITHDRAWAL' AND source_account_id IS NOT NULL AND target_account_id IS NULL) OR
        (transaction_type = 'TRANSFER' AND source_account_id IS NOT NULL AND target_account_id IS NOT NULL)
    )
);