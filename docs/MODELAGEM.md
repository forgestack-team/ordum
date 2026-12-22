# Modelagem de dados

Tabelas e classes de domínio do Ordum. É a referência para as migrations e para as entidades JPA. Os termos do negócio estão no [Glossário](../GLOSSARY.md); o andamento de cada parte está no Jira.

Padrão de idioma: tabelas, colunas, classes e enums em **inglês**; documentação em **português**.

## Decisões que valem para todas as tabelas

| Decisão | Detalhe |
| :--- | :--- |
| **Identificador** | `UUID` versão 7 nas tabelas do domínio financeiro, **gerado pelo banco** (`DEFAULT uuidv7()`); o frontend não envia `id`. O UUIDv7 começa com o horário de criação, então os IDs saem em ordem aproximada de criação (bom para o índice da chave primária) e não revelam a quantidade de registros. O PostgreSQL 18 tem a função nativa `uuidv7()`. |
| **Saldo** | A conta guarda apenas o **saldo inicial**. O **saldo atual é calculado**: saldo inicial + receitas confirmadas − despesas confirmadas. Não existe coluna de saldo atual. Detalhes em [Regras de negócio](REGRAS_DO_NEGOCIO.md). |
| **Valores monetários** | `NUMERIC(19,2)` no banco e `BigDecimal` no Java. Reais, duas casas decimais. |
| **Auditoria** | Toda tabela do domínio financeiro tem `created_at` e `updated_at` (`TIMESTAMPTZ`, preenchidos com `now()`). |
| **Datas financeiras** | Sem horário (`DATE` / `LocalDate`). |
| **Relacionamentos** | A lista de lançamentos de uma conta **não é uma coluna**: é o relacionamento JPA (`@OneToMany`) que usa a coluna `account_id` de `transactions`. |
| **Categoria** | Tabela própria, usada pelos lançamentos. |
| **Status do lançamento** | `PENDING` (pendente) ou `CONFIRMED` (confirmado: já pago ou recebido). |

## Diagrama de relacionamento (DER)

```mermaid
erDiagram
    ACCOUNTS ||--o{ TRANSACTIONS : "account_id"
    CATEGORIES ||--o{ TRANSACTIONS : "category_id"

    ACCOUNTS {
        UUID id PK "uuidv7()"
        VARCHAR name
        VARCHAR institution
        VARCHAR type "CHECKING | SAVINGS | CASH"
        NUMERIC initial_balance "default 0.00"
        BOOLEAN visible_in_dashboard "default true"
        DATE reference_date
        TIMESTAMPTZ created_at
        TIMESTAMPTZ updated_at
    }

    CATEGORIES {
        UUID id PK "uuidv7()"
        VARCHAR name
        VARCHAR type "INCOME | EXPENSE"
        TIMESTAMPTZ created_at
        TIMESTAMPTZ updated_at
    }

    TRANSACTIONS {
        UUID id PK "uuidv7()"
        VARCHAR description
        NUMERIC amount "CHECK > 0"
        VARCHAR type "INCOME | EXPENSE"
        VARCHAR status "PENDING | CONFIRMED"
        DATE due_date
        DATE effective_date "nulo enquanto pendente"
        VARCHAR payment_method "CASH | PIX | CARD"
        VARCHAR counterparty "remetente ou destinatario"
        UUID account_id FK
        UUID category_id FK
        TIMESTAMPTZ created_at
        TIMESTAMPTZ updated_at
    }
```

## Tabelas

### `accounts` (migration `V2__create_accounts_table.sql`)

Onde o dinheiro está guardado, como Nubank, Banco Inter ou carteira física.

| Coluna | Tipo | Regras | Descrição |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | PK, `DEFAULT uuidv7()` | Identificador |
| `name` | `VARCHAR(100)` | `NOT NULL`, não pode ser vazio | Nome da conta |
| `institution` | `VARCHAR(100)` | `NOT NULL`, não pode ser vazio | Instituição (ex.: Nubank). Para dinheiro em espécie, a carteira. |
| `type` | `VARCHAR(20)` | `NOT NULL`, `CHECK IN ('CHECKING','SAVINGS','CASH')` | Corrente, poupança ou dinheiro |
| `initial_balance` | `NUMERIC(19,2)` | `NOT NULL`, `DEFAULT 0.00` | Saldo inicial. Pode ser negativo (saldos negativos são permitidos). |
| `visible_in_dashboard` | `BOOLEAN` | `NOT NULL`, `DEFAULT TRUE` | Se `FALSE`, a conta fica fora do saldo do painel. Continua com saldo próprio e entra no saldo geral. |
| `reference_date` | `DATE` | `NOT NULL` | Dia ao qual o saldo inicial se refere |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Criação |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Última atualização |

### `categories` (migration `V3__create_categories_table.sql`)

Classificação dos lançamentos, como Alimentação, Moradia ou Salário.

| Coluna | Tipo | Regras | Descrição |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | PK, `DEFAULT uuidv7()` | Identificador |
| `name` | `VARCHAR(80)` | `NOT NULL`, não pode ser vazio | Nome da categoria |
| `type` | `VARCHAR(20)` | `NOT NULL`, `CHECK IN ('INCOME','EXPENSE')` | Receita ou despesa |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Criação |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Última atualização |

### `transactions` (migration `V4__create_transactions_table.sql`)

Cada receita ou despesa **única**. Recorrências e parcelamentos ainda não fazem parte do modelo.

| Coluna | Tipo | Regras | Descrição |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | PK, `DEFAULT uuidv7()` | Identificador |
| `description` | `VARCHAR(200)` | `NOT NULL`, não pode ser vazio | Nome do lançamento (ex.: "Aluguel") |
| `amount` | `NUMERIC(19,2)` | `NOT NULL`, `CHECK (amount > 0)` | Valor, sempre positivo; o sinal vem do `type` |
| `type` | `VARCHAR(20)` | `NOT NULL`, `CHECK IN ('INCOME','EXPENSE')` | Receita ou despesa |
| `status` | `VARCHAR(20)` | `NOT NULL`, `DEFAULT 'PENDING'`, `CHECK IN ('PENDING','CONFIRMED')` | Pendente ou confirmado |
| `due_date` | `DATE` | `NOT NULL` | Data prevista |
| `effective_date` | `DATE` | Nulo enquanto `PENDING`; obrigatório quando `CONFIRMED` | Data em que foi pago ou recebido |
| `payment_method` | `VARCHAR(20)` | `CHECK IN ('CASH','PIX','CARD')`, pode ser nulo | Dinheiro, Pix ou cartão |
| `counterparty` | `VARCHAR(150)` | Pode ser nulo | Remetente (receita) ou destinatário/empresa (despesa). Diferencia, por exemplo, contas de energia de locais distintos. |
| `account_id` | `UUID` | `NOT NULL`, FK para `accounts(id)` | Conta do lançamento |
| `category_id` | `UUID` | `NOT NULL`, FK para `categories(id)` | Categoria do lançamento |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Criação |
| `updated_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT now()` | Última atualização |

Restrição de consistência sugerida: `CHECK ((status = 'CONFIRMED') = (effective_date IS NOT NULL))`, para que um lançamento só tenha data efetiva quando estiver confirmado.

Índice sugerido: `(account_id, due_date)`, para as listagens por conta e período.

**Convenção de nomes das constraints** (a mesma da `V1`): `pk_<tabela>`, `fk_<tabela>_<referência>`, `ck_<tabela>_<regra>`, `uk_<tabela>_<coluna>` para constraints `UNIQUE` e `ux_<tabela>_<coluna>` para índices únicos.

## Diagrama de classes

Pacote `br.com.ordum.domain`.

```mermaid
classDiagram
    direction TB

    class AccountType {
        <<enumeration>>
        CHECKING
        SAVINGS
        CASH
    }

    class TransactionType {
        <<enumeration>>
        INCOME
        EXPENSE
    }

    class TransactionStatus {
        <<enumeration>>
        PENDING
        CONFIRMED
    }

    class PaymentMethod {
        <<enumeration>>
        CASH
        PIX
        CARD
    }

    class Account {
        -UUID id
        -String name
        -String institution
        -AccountType type
        -BigDecimal initialBalance
        -boolean visibleInDashboard
        -LocalDate referenceDate
        -Instant createdAt
        -Instant updatedAt
    }

    class Category {
        -UUID id
        -String name
        -TransactionType type
        -Instant createdAt
        -Instant updatedAt
    }

    class Transaction {
        -UUID id
        -String description
        -BigDecimal amount
        -TransactionType type
        -TransactionStatus status
        -LocalDate dueDate
        -LocalDate effectiveDate
        -PaymentMethod paymentMethod
        -String counterparty
        -Account account
        -Category category
        -Instant createdAt
        -Instant updatedAt
        +confirm(LocalDate effectiveDate) void
        +unconfirm() void
    }

    class BalanceSummary {
        <<record>>
        +BigDecimal currentBalance
        +BigDecimal projectedBalance
        +BigDecimal totalConfirmedIncome
        +BigDecimal totalConfirmedExpense
        +BigDecimal totalPendingIncome
        +BigDecimal totalPendingExpense
    }

    Account --> AccountType
    Category --> TransactionType
    Transaction --> TransactionType
    Transaction --> TransactionStatus
    Transaction --> PaymentMethod
    Account "1" --> "*" Transaction : transactions
    Transaction "*" --> "1" Category : category
```

Notas sobre o mapeamento JPA:

- Enums com `@Enumerated(EnumType.STRING)`, para gravar o nome no banco e casar com os `CHECK`.
- `Transaction` é o lado dono do relacionamento (`@ManyToOne(fetch = FetchType.LAZY)` para `Account` e `Category`). `Account` pode expor a lista com `@OneToMany(mappedBy = "account")`, sem coluna própria.
- `createdAt` e `updatedAt` podem ser preenchidos por `@CreationTimestamp` e `@UpdateTimestamp`; a trigger no banco não é necessária.
- `BalanceSummary` não é entidade: é um objeto calculado a partir de `initialBalance` e dos lançamentos. Nenhum valor de saldo é gravado em `accounts`.
- `ddl-auto: validate` exige que nomes e tipos das entidades batam com as migrations.

## Como o saldo é calculado

Para cada conta:

```text
saldo atual    = initial_balance + soma(receitas CONFIRMED) − soma(despesas CONFIRMED)
saldo previsto = saldo atual + soma(receitas PENDING) − soma(despesas PENDING)   (até a data escolhida)
```

O **saldo geral** soma todas as contas. O **saldo do painel** soma apenas as contas com `visible_in_dashboard = TRUE`, e os totais de receitas e despesas do dashboard seguem essa mesma regra. Transferências debitam a conta de origem e creditam a de destino.

## Transferências (`V5`)

A tabela `transfers` será modelada junto com a implementação (SCRUM-48), a partir das [regras de transferência](REGRAS_DO_NEGOCIO.md#transferências): conta de origem, conta de destino, valor e data efetiva. A `V5` só entra na `dev` depois da `V4`.

## Fora do modelo atual

- **Investimentos**, inclusive o tipo de conta `INVESTMENT`.
- **Recorrências:** fazem parte do MVP, mas a tabela e o vínculo com `transactions` virão em migration futura.
- **Parcelamentos, metas e cofrinhos.**

A tabela `users` da `V1` existe apenas para validar o Flyway. Não há autenticação no MVP, e `accounts` não se relaciona com `users`.
