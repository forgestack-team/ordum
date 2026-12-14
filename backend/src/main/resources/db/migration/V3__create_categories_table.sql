CREATE TABLE categories (
    -- Gera o identificador quando ele não é informado na inserção.
                            id          UUID         NOT NULL DEFAULT uuidv7(),

                            name        VARCHAR(80)  NOT NULL,
                            type        VARCHAR(20)  NOT NULL,

    -- Valores iniciais de auditoria; atualizações serão tratadas pelo Hibernate.
                            created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
                            updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),

                            CONSTRAINT pk_categories PRIMARY KEY (id),

                            CONSTRAINT ck_categories_name_not_blank
                                CHECK (LENGTH(TRIM(name)) > 0),

                            CONSTRAINT ck_categories_type
                                CHECK (type IN ('INCOME', 'EXPENSE'))
);