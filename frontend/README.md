# SISA — Frontend

SPA em Angular 22 (standalone components + signals) do SISA. Visão geral do projeto, arquitetura e como subir tudo com Docker: [README da raiz](../README.md).

## Desenvolvimento

```bash
cp .env.example .env     # API_URL (relativa) e BACKEND_URL (para onde o proxy do ng serve encaminha /api)
pnpm install
pnpm start               # http://localhost:4200
```

`pnpm start`, `pnpm build`, `pnpm watch` e `pnpm test` geram `src/environments/environment.ts` a partir do `.env` (`scripts/generate-env.mjs`). O arquivo não é versionado: use `pnpm env` para gerá-lo sem rodar mais nada (por exemplo, para o editor parar de reclamar num clone novo). Sem `.env`, `API_URL` vira `/api/v1`, que funciona atrás do nginx do Docker Compose.

## Arquitetura

Organizada por **features**: tudo o que pertence a uma funcionalidade fica junto dela.

```
src/
├── app/
│   ├── core/            infraestrutura global, uma instância só
│   │   ├── auth/          AuthSession, cliente de /me e /auth, papéis e rótulos
│   │   ├── guards/        acesso por papel, redirecionamento para login
│   │   └── interceptors/  401 (sessão expirada) e troca obrigatória de senha
│   ├── layout/          estrutura visual das rotas
│   │   ├── main-layout/   barra superior, gaveta no celular e a página roteada
│   │   ├── sidebar/       menu filtrado por papel (+ account-menu)
│   │   └── auth-layout/   tela dividida das páginas de acesso
│   ├── shared/          reutilizável e sem conhecimento de uma feature
│   │   ├── components/    brand, call-station, field, icon, journey-timeline, pagination, page-header, queue-list, section-card, side-panel, toast, visit-flow-actions
│   │   ├── directives/    máscara de CPF
│   │   ├── data-access/   dados lidos por várias features (tipos de atendimento, ambientes, fichas, fluxo da visita, clínica)
│   │   ├── models/        tipos genéricos (página)
│   │   └── utils/         tratamento de erro da API
│   ├── features/        o negócio
│   │   ├── auth/            login, troca de senha, sem acesso
│   │   ├── reception/       emissão da ficha
│   │   ├── triage/          ficha de triagem (Manchester)
│   │   ├── patients/        cadastro e busca de pacientes
│   │   ├── users/           contas e papéis
│   │   ├── service-types/   tipos de atendimento
│   │   ├── environments/    ambientes (recepção, consultórios, salas de coleta...)
│   │   ├── clinic/          dados da clínica (nome, CNPJ, CNES)
│   │   ├── caller/          painel de chamadas da TV (SSE, sino e voz)
│   │   └── totem/           retirada de senha
│   ├── app.routes.ts    layouts + features carregadas sob demanda
│   └── app.config.ts
├── styles/              tokens de design e estilos globais
├── environments/        gerado do .env (não versionado)
└── testing/             utilitários de teste
```

Dentro de cada feature:

```
features/<feature>/
├── pages/          componentes ligados a rotas (com seus testes)
├── components/     componentes só desta feature
├── data-access/    clientes da API e tipos de requisição/resposta
├── models/         modelos e formulários (quando houver)
└── <feature>.routes.ts
```

### Regras de dependência

| Camada | Pode importar de |
|--------|------------------|
| `shared` | `shared` |
| `core` | `core`, `shared` |
| `layout` | `layout`, `core`, `shared` |
| `features/<x>` | a própria `<x>`, `core`, `shared` |
| `app/*` (raiz) | tudo, é onde as peças se ligam |

Uma feature **nunca** importa outra, nem o `layout`. Se duas precisam do mesmo código, ele vai para `shared/`; um componente usado por uma feature só continua nela, mesmo que pareça reutilizável. As regras são verificadas por:

```bash
pnpm check:arch
```

### Convenção de CSS (BEM)

- **Bloco** = nome do componente sem o prefixo `app-` (`.side-panel`, `.service-types`); o elemento raiz do template leva a classe do bloco, e `:host` só define `display`.
- **Elemento** = `bloco__elemento`, sempre plano (nunca `a__b__c`); **modificador** = `bloco--estado` ou `bloco__elemento--estado`, aplicado junto da classe base (`class="btn btn--primary"`).
- Estilos de componente usam apenas classes (sem seletores de tag nem `data-*` para variação visual); no SCSS, `&__x` e `&--y` aninhados dentro do bloco.
- Blocos globais reutilizáveis ficam em `src/styles` (`btn`, `input`, `select`, `check`, `table`, `toolbar`, `badge`, `grid`...). Utilitários sem prefixo: `mono`, `visually-hidden`.
- Exceção: dentro de `.table`, `thead`/`th`/`td` continuam estilizados por tag.

### Rotas

Cada feature declara as próprias rotas em `<feature>.routes.ts` (com os guardas de papel) e o `app.routes.ts` as carrega com `loadChildren`, dentro do layout certo: `AuthLayout` para o acesso, `MainLayout` para o app, e sem layout para o totem e o painel da TV.

## Testes e build

```bash
pnpm test
pnpm build
```
