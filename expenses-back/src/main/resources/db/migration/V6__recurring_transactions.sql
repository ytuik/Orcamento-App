CREATE TABLE IF NOT EXISTS recurring_transaction (
    id               BIGSERIAL PRIMARY KEY,
    description      VARCHAR(255)             NOT NULL,
    establishment    VARCHAR(255),
    amount           DOUBLE PRECISION         NOT NULL CHECK (amount > 0),
    transaction_type INTEGER                  NOT NULL CHECK (transaction_type IN (1, 2)),
    account_id       BIGINT                   REFERENCES account (id),
    credit_card_id   BIGINT                   REFERENCES credit_card (id),
    category_id      BIGINT                   REFERENCES category (id),
    day_of_month     INTEGER                  NOT NULL CHECK (day_of_month BETWEEN 1 AND 31),
    start_date       DATE                     NOT NULL,
    end_date         DATE,
    is_active        BOOLEAN                  NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP WITH TIME ZONE,

    CONSTRAINT chk_recurring_exactly_one_target
        CHECK ((account_id IS NOT NULL) <> (credit_card_id IS NOT NULL)),
    CONSTRAINT chk_recurring_date_range
        CHECK (end_date IS NULL OR end_date >= start_date)
);

CREATE TABLE IF NOT EXISTS recurring_transaction_execution (
    id                         BIGSERIAL PRIMARY KEY,
    recurring_transaction_id   BIGINT                   NOT NULL REFERENCES recurring_transaction (id) ON DELETE CASCADE,
    reference_year             INTEGER                  NOT NULL,
    reference_month            INTEGER                  NOT NULL CHECK (reference_month BETWEEN 1 AND 12),
    scheduled_date             DATE                     NOT NULL,
    status                     VARCHAR(20)              NOT NULL DEFAULT 'PENDING'
                                                        CHECK (status IN ('PENDING', 'CONFIRMED', 'SKIPPED')),
    pending_transaction_id     BIGINT                   REFERENCES pending_transaction (id) ON DELETE SET NULL,
    transaction_id             BIGINT                   REFERENCES transaction (id) ON DELETE RESTRICT,
    credit_card_transaction_id BIGINT                   REFERENCES credit_card_transaction (id) ON DELETE RESTRICT,
    created_at                 TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at                 TIMESTAMP WITH TIME ZONE,

    CONSTRAINT uq_recurring_execution_period
        UNIQUE (recurring_transaction_id, reference_year, reference_month),
    CONSTRAINT chk_recurring_execution_single_final_tx
        CHECK (NOT (transaction_id IS NOT NULL AND credit_card_transaction_id IS NOT NULL))
);

CREATE INDEX IF NOT EXISTS idx_recurring_active_day
    ON recurring_transaction (is_active, day_of_month);

CREATE INDEX IF NOT EXISTS idx_recurring_exec_period_status
    ON recurring_transaction_execution (reference_year, reference_month, status);
