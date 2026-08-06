# SISA — Sistema Integrado de Senhas e Atendimento

Sistema de chamada de senhas e controle de atendimento para posto de saúde.

## Estrutura do monorepo

```
sisa/
├── backend/          # API REST — Java 21 + Spring Boot 4 (Maven)
├── frontend/         # SPA — Angular 22 (build/dev server via esbuild + Vite)
├── docker-compose.yml
└── .env.example
```

## Pré-requisitos

- Docker e Docker Compose
- Java 21+ e Maven (ou use o wrapper `./mvnw` dentro de `backend/`)
- Node.js 22+ e pnpm (para rodar o frontend fora de container)

## Subindo tudo com Docker Compose

```bash
cp .env.example .env
docker compose up -d --build
```

Isso sobe:

- **PostgreSQL** em `localhost:5432` (banco/usuário/senha `sisa`/`sisa`/`sisa` por padrão — ajuste no `.env`)
- **Backend** (Spring Boot) em `http://localhost:8080`
- **Frontend** (Angular via nginx) em `http://localhost:4200`

O frontend faz proxy de `/api/` para o backend dentro da rede do Compose, então não é necessário configurar CORS nem URLs absolutas.

Para rodar só o banco (e o backend/frontend localmente, fora de container), suba apenas o serviço `db`:

```bash
docker compose up -d db
```

## Rodando o backend

```bash
cd backend
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`. As credenciais do banco são lidas das variáveis de ambiente `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` (ver `backend/src/main/resources/application.yml`).

## Rodando o frontend

```bash
cd frontend
pnpm install
pnpm start
```

A aplicação sobe em `http://localhost:4200`.

## Stack

- **Backend**: Java 21, Spring Boot 4, Spring Web, Spring Data JPA, Bean Validation, Lombok, PostgreSQL driver
- **Frontend**: Angular 22, SCSS, roteamento standalone
- **Banco de dados**: PostgreSQL 16 (via Docker Compose)
