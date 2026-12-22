# Ordum

Aplicativo de finanças pessoais desenvolvido por um grupo de estudo, com foco em aprendizado e evolução incremental.

## Como executar

Pré-requisitos: Docker, JDK 21 e Node 24 (veja `.sdkmanrc` e `.nvmrc`).

```bash
make setup       # cria infra/.env, sobe o banco e instala o frontend
make run-back    # API em http://localhost:8080
make run-front   # Angular
make test-all    # testes de backend e frontend
```

`make help` lista os demais comandos. Detalhes em [infra](infra/README.md), [backend](backend/README.md) e [frontend](frontend/README.md).

## Documentação

- [Glossário](GLOSSARY.md): o que cada termo do negócio significa.
- [Regras de negócio](docs/REGRAS_DO_NEGOCIO.md): escopo do MVP, comportamento e cenários de aceite.
- [Modelagem](docs/MODELAGEM.md): tabelas e classes.
- [Arquitetura](docs/ARQUITETURA.md): tecnologias, API e fluxo de trabalho.
- [Design System](docs/DESIGN_SYSTEM.md): base visual do frontend.

Tarefas e andamento ficam no [Jira](https://grupo-de-estudo.atlassian.net/browse/SCRUM).
