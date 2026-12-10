CREATE TABLE IF NOT EXISTS debt (
    id                    BIGSERIAL PRIMARY KEY,
    direction             VARCHAR(20)              NOT NULL CHECK (direction IN ('RECEIVABLE', 'PAYABLE')),
    counterparty_name     VARCHAR(255)             NOT NULL,
    description           TEXT                     NOT NULL,
    total_amount          DOUBLE PRECISION         NOT NULL CHECK (total_amount > 0),
    expected_installments INTEGER                  NOT NULL DEFAULT 1 CHECK (expected_installments >= 1),
    debt_date             DATE                     NOT NULL,
    next_due_date         DATE,
    status                VARCHAR(20)              NOT NULL DEFAULT 'OPEN'
                                                   CHECK (status IN ('OPEN', 'PARTIALLY_PAID', 'PAID', 'CANCELLED')),
    origin_transaction_id BIGINT                   REFERENCES transaction (id) ON DELETE RESTRICT,
    notes                 TEXT,
    created_at            TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at            TIMESTAMP WITH TIME ZONE
);

CREATE TABLE IF NOT EXISTS debt_payment (
    id             BIGSERIAL PRIMARY KEY,
    debt_id        BIGINT                   NOT NULL REFERENCES debt (id) ON DELETE CASCADE,
    amount         DOUBLE PRECISION         NOT NULL CHECK (amount > 0),
    payment_date   DATE                     NOT NULL,
    transaction_id BIGINT                   REFERENCES transaction (id) ON DELETE RESTRICT,
    notes          VARCHAR(255),
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_debt_direction_status ON debt (direction, status);
CREATE INDEX IF NOT EXISTS idx_debt_next_due_date    ON debt (next_due_date) WHERE status IN ('OPEN', 'PARTIALLY_PAID');
CREATE INDEX IF NOT EXISTS idx_debt_payment_debt_id  ON debt_payment (debt_id);
