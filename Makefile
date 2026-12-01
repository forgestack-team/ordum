.DEFAULT_GOAL := help

INFRA_DIR := infra
BACKEND_DIR := backend
FRONTEND_DIR := frontend
COMPOSE := docker compose --env-file $(INFRA_DIR)/.env -f $(INFRA_DIR)/compose.yaml

.PHONY: help env up down status logs run-back run-front test-back test-front test-all clean reset-db setup

help: ## Exibe esta lista de comandos.
	@awk 'BEGIN { FS = ":.*##"; printf "Uso: make <comando>\n\nComandos disponíveis:\n" } /^[a-zA-Z_-]+:.*##/ { printf "  %-14s %s\n", $$1, $$2 }' $(MAKEFILE_LIST)

env: ## Cria infra/.env a partir do modelo, se ainda não existir.
	@test -f $(INFRA_DIR)/.env || cp $(INFRA_DIR)/.env.example $(INFRA_DIR)/.env
	@echo "Configuração local disponível em $(INFRA_DIR)/.env."

up: env ## Inicia o PostgreSQL em segundo plano.
	@$(COMPOSE) up -d --wait

down: env ## Remove os containers, preservando os dados do banco.
	@$(COMPOSE) down

status: env ## Mostra o estado dos containers da infraestrutura.
	@$(COMPOSE) ps

logs: env ## Exibe e acompanha os logs do PostgreSQL.
	@$(COMPOSE) logs -f database

run-back: ## Inicia a API Spring Boot localmente na porta 8080.
	@cd $(BACKEND_DIR) && ./gradlew bootRun

run-front: ## Inicia o frontend Angular (instala dependência se necessário).
	@test -d $(FRONTEND_DIR)/node_modules || (cd $(FRONTEND_DIR) && npm ci)
	@cd $(FRONTEND_DIR) && npm start

test-back: ## Executa a suíte de testes do backend.
	@cd $(BACKEND_DIR) && ./gradlew test

test-front: ## Executa a suíte de testes do frontend.
	@cd $(FRONTEND_DIR) && npm test -- --watch=false

test-all: test-back test-front ## Executa testes do backend e do frontend.

clean: ## Remove artefatos locais de build do backend e frontend.
	@cd $(BACKEND_DIR) && ./gradlew clean
	@if [ -d $(FRONTEND_DIR) ]; then cd $(FRONTEND_DIR) && npm run clean --if-present; fi

reset-db: env ## Remove containers e volume do banco (apaga todos os dados locais).
	@read -p "Isso apaga todos os dados locais. Continuar? [y/N] " r && [ "$$r" = "y" ]
	@$(COMPOSE) down -v

setup: up ## Prepara o ambiente: cria o .env, sobe o banco e instala o frontend.
	@test -d $(FRONTEND_DIR)/node_modules || (cd $(FRONTEND_DIR) && npm ci)
