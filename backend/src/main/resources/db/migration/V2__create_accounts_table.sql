CREATE TABLE accounts
(
    id                   UUID           NOT NULL DEFAULT uuidv7(),
    name                 VARCHAR(100)   NOT NULL,
    institution          VARCHAR(100)   NOT NULL,
    type                 VARCHAR(20)    NOT NULL,
    initial_balance      NUMERIC(19, 2) NOT NULL DEFAULT 0.00,
    visible_in_dashboard BOOLEAN        NOT NULL DEFAULT TRUE,
    reference_date       DATE           NOT NULL,
    created_at           TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at           TIMESTAMPTZ    NOT NULL DEFAULT now(),

    CONSTRAINT pk_accounts PRIMARY KEY (id),

    CONSTRAINT ck_accounts_name_not_blank
        CHECK ( LENGTH(TRIM(name)) > 0),

    CONSTRAINT ck_accounts_institution_not_blank
        CHECK ( LENGTH(TRIM(institution)) > 0),

    CONSTRAINT ck_accounts_type
        CHECK ( type IN ('CHECKING', 'SAVINGS', 'CASH'))
);