# SISA — Frontend

SPA em Angular 22 (standalone components + signals) do SISA. Visão geral do projeto, arquitetura e como subir tudo com Docker: [README da raiz](../README.md).

## Desenvolvimento

```bash
cp .env.example .env     # define API_URL
pnpm install
pnpm start               # http://localhost:4200
```

`pnpm start`, `pnpm build`, `pnpm watch` e `pnpm test` geram `src/environments/environment.ts` a partir do `.env` (`scripts/generate-env.mjs`). O arquivo não é versionado: use `pnpm env` para gerá-lo sem rodar mais nada (por exemplo, para o editor parar de reclamar num clone novo). Sem `.env`, `API_URL` vira `/api/v1`, que funciona atrás do nginx do Docker Compose.

## Estrutura

```
src/app/
├── features/   reception, triage, caller (painel SSE), specialty-totem
├── shared/     design system (tokens e componentes de UI) e cliente HTTP
└── styles/
```

## Testes e build

```bash
pnpm test
pnpm build
```
