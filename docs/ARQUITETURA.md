# Arquitetura

## Estrutura do repositório

```text
ordum/
├── GLOSSARY.md          # Termos do negócio
├── docs/                # Arquitetura, modelagem, regras e design system
├── infra/               # Docker Compose (PostgreSQL 18) e .env.example
├── backend/             # API Spring Boot (Java 21, Gradle Wrapper)
├── frontend/            # SPA Angular 22
└── Makefile             # Comandos do ambiente local
```

## Tecnologias

| Camada | Escolha |
|---|---|
| Backend | Java 21, Spring Boot 4.1.2, Gradle Wrapper |
| Frontend | Angular 22 com componentes standalone e Angular Material |
| Banco | PostgreSQL 18 via Docker Compose |
| Migrações | Flyway |
| Versões locais | `.nvmrc` (Node) e `.sdkmanrc` (Java) |

O banco roda no Docker; backend e frontend rodam localmente. Credenciais ficam fora do Git, com as variáveis documentadas em `infra/.env.example`.

## Backend

Pacote base `br.com.ordum`, com `controller`, `service`, `repository`, `dto`, `domain` e `config`. Entidades JPA não são expostas na API. Operações que alteram vários registros são transacionais.

- **Idioma:** código e banco em inglês; documentação em português.
- **Identificadores:** UUID versão 7 gerado pelo banco.
- **Dinheiro:** `BigDecimal` e `NUMERIC(19,2)`.
- **Datas financeiras:** sem horário (`LocalDate` / `DATE`).
- **Saldos:** calculados, nunca gravados.
- **Validação:** o backend valida tudo; o frontend não é a única barreira.

## Migrações

O Flyway é o dono do esquema, e o Hibernate apenas o confere (`ddl-auto: validate`). Há uma migration por funcionalidade:

| Versão | Conteúdo |
|---|---|
| `V1` | `users`, criada apenas para validar o Flyway |
| `V2` | contas |
| `V3` | categorias |
| `V4` | lançamentos |
| `V5` | transferências |

As versões entram na `dev` **em ordem**: a execução fora de ordem está desligada, então um banco que já aplicou uma versão maior falha ao receber uma menor. Uma migration já integrada não é editada.

## API REST

Prefixo `/api/v1`, com recursos em inglês e erros uniformes.

| Recurso | Operações |
|---|---|
| `/accounts` | Listar, cadastrar e editar |
| `/categories` | Listar, cadastrar e editar |
| `/transactions` | Listar com filtros, cadastrar, editar, excluir, confirmar e desfazer |
| `/transfers` | Listar, criar e excluir |
| `/recurrences` | Listar, criar e encerrar |
| `/dashboard/summary` | Saldos atual e previsto, por conta e totais |

## Frontend

Componentes standalone e formulários reativos. O `proxy.conf.json` encaminha `/api` para a porta 8080. Toda tela mostra carregamento, lista vazia e erro. Cores e componentes seguem o [Design System](DESIGN_SYSTEM.md).

## Testes

- Unitários para cálculos de dinheiro, datas e recorrência.
- Integração com PostgreSQL para migrações, persistência e transferências.
- Frontend para cadastro, confirmação e respostas de erro.

`make test-all` roda backend e frontend. O GitHub Actions roda os dois em cada PR.

## Fluxo de trabalho

Tarefas, responsáveis e andamento ficam **somente no Jira**.

1. Criar a branch a partir da `dev`: `<tipo>/SCRUM-<n>-<slug>`, por exemplo `feat/SCRUM-45-contas-api`.
2. Abrir PR para a `dev`, com objetivo, alterações, validações e pendências.
3. Fazer o merge com 1 aprovação, conversas resolvidas e testes verdes.
4. Conferir o comportamento na `dev` e só então concluir o ticket.
5. No fim da sprint, revisar o conjunto e abrir uma PR da `dev` para a `main`, com **merge commit**.

A `main` recebe apenas PRs vindas da `dev`.
