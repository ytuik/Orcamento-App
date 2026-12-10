CREATE TABLE IF NOT EXISTS pending_transaction (
    id                     BIGSERIAL PRIMARY KEY,
    description            TEXT                     NOT NULL,
    establishment          VARCHAR(255),
    amount                 DOUBLE PRECISION         NOT NULL CHECK (amount > 0),
    transaction_date       DATE                     NOT NULL DEFAULT CURRENT_DATE,
    transaction_type       INTEGER                  NOT NULL DEFAULT 2 CHECK (transaction_type IN (1, 2)),
    account_id             BIGINT                   REFERENCES account (id),
    credit_card_id         BIGINT                   REFERENCES credit_card (id),
    number_of_installments INTEGER                  CHECK (number_of_installments IS NULL OR number_of_installments >= 1),
    category_id            BIGINT                   REFERENCES category (id),
    comment                VARCHAR(255),
    status                 VARCHAR(20)              NOT NULL DEFAULT 'PENDING'
                                                    CHECK (status IN ('PENDING', 'DEFERRED')),
    deferred_until         DATE,
    source                 VARCHAR(20)              NOT NULL DEFAULT 'MANUAL'
                                                    CHECK (source IN ('MANUAL', 'WEBHOOK', 'RECURRING')),
    external_id            VARCHAR(255),
    raw_payload            TEXT,
    created_at             TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at             TIMESTAMP WITH TIME ZONE,

    CONSTRAINT chk_pending_single_target
        CHECK (NOT (account_id IS NOT NULL AND credit_card_id IS NOT NULL)),
    CONSTRAINT chk_pending_installments_only_for_card
        CHECK (number_of_installments IS NULL OR credit_card_id IS NOT NULL)
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_pending_transaction_external_id
    ON pending_transaction (external_id)
    WHERE external_id IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_pending_transaction_status_date
    ON pending_transaction (status, transaction_date);

CREATE INDEX IF NOT EXISTS idx_pending_transaction_account_id
    ON pending_transaction (account_id)
    WHERE account_id IS NOT NULL;
