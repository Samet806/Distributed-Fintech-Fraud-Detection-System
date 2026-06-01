CREATE TABLE transactions (
    transaction_id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    amount NUMERIC(19, 4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    merchant_name VARCHAR(255) NOT NULL,
    location VARCHAR(255),

    channel VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,

    timestamp TIMESTAMP,
    is_fraud BOOLEAN NOT NULL DEFAULT FALSE,
    fraud_reason VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT chk_channel CHECK (channel IN ('ONLINE', 'OFFLINE', 'MOBILE', 'ATM')),
    CONSTRAINT chk_status CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED', 'CANCELLED'))
);

CREATE INDEX idx_transactions_user_id ON transactions(user_id);
CREATE INDEX idx_transactions_status ON transactions(status);