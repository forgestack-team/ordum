CREATE TABLE transactions
(
    id             UUID           NOT NULL DEFAULT uuidv7(),
    description    VARCHAR(255)   NOT NULL,
    amount         NUMERIC(19, 2) NOT NULL,
    type           VARCHAR(20)    NOT NULL,
    status         VARCHAR(20)    NOT NULL DEFAULT 'PENDING',
    expected_date  DATE           NOT NULL,
    effective_date DATE,
    payment_method VARCHAR(20),
    counterparty   VARCHAR(150),
    account_id     UUID           NOT NULL,
    category_id    UUID           NOT NULL,
    created_at     TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ    NOT NULL DEFAULT now(),

    CONSTRAINT pk_transactions PRIMARY KEY (id),

    CONSTRAINT fk_transactions_account
        FOREIGN KEY (account_id) REFERENCES accounts (id),

    CONSTRAINT fk_transactions_category
        FOREIGN KEY (category_id) REFERENCES categories (id),

    CONSTRAINT ck_transactions_description_not_blank
        CHECK (LENGTH(TRIM(description)) > 0),

    CONSTRAINT ck_transactions_amount_positive
        CHECK (amount > 0),

    CONSTRAINT ck_transactions_type
        CHECK (type IN ('INCOME', 'EXPENSE')),

    CONSTRAINT ck_transactions_status
        CHECK (status IN ('PENDING', 'CONFIRMED')),

    CONSTRAINT ck_transactions_payment_method
        CHECK (payment_method IS NULL OR payment_method IN ('CASH', 'PIX', 'CARD')),

    CONSTRAINT ck_transactions_effective_date_status
        CHECK (
            (status = 'PENDING' AND effective_date IS NULL)
                OR (status = 'CONFIRMED' AND effective_date IS NOT NULL)
            )
);

CREATE INDEX idx_transactions_account_id ON transactions (account_id);
CREATE INDEX idx_transactions_category_id ON transactions (category_id);
CREATE INDEX idx_transactions_expected_date ON transactions (expected_date);
CREATE INDEX idx_transactions_status ON transactions (status);
CREATE INDEX idx_transactions_type ON transactions (type);
