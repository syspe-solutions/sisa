# SISA — Frontend

SPA em Angular 22 (standalone components + signals) do SISA. Visão geral do projeto, arquitetura e como subir tudo com Docker: [README da raiz](../README.md).

## Desenvolvimento

```bash
cp .env.example .env     # define API_URL
pnpm install
pnpm start               # http://localhost:4200
```

`pnpm start` gera `src/environments/environment.ts` a partir do `.env` (`scripts/generate-env.mjs`).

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
