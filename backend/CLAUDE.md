# CLAUDE.md

Guia de contexto para o Claude Code ao trabalhar neste repositório (backend SISA).

# SISA Backend

Spring Boot 4 / Java 21 REST API following **hexagonal architecture (ports & adapters)**, organized in technical layers rather than per-module packages, exposed as a versioned API.

## Module layout

The codebase is split by architectural layer under `br.com.sisa`, and each layer is further split by bounded-context module (e.g. `triage`) where it makes sense:

```
br.com.sisa/
├── domain/
│   └── <module>/            entities, value objects, domain-specific exceptions — plain Java, no framework annotations
├── application/
│   ├── usecases/<module>/   input ports: one interface per use case (e.g. CreateTriageUseCase) + a commands/ subpackage for command records
│   ├── ports/out/           output ports: interfaces the application needs from the outside (repositories, gateways)
│   └── services/            use case implementations (@Service), depend only on ports
├── adapters/
│   ├── inbound/
│   │   ├── controller/v{n}/ REST controllers (driving adapter), nested by API version
│   │   ├── dto/v{n}/        request/response DTOs, nested by API version
│   │   └── mappers/v{n}/    DTO <-> command/domain mappers, nested by API version
│   └── outbound/<module>/   JPA entities, Spring Data repository, persistence adapter + mapper (driven adapter)
└── infrastructure/
    └── config/              cross-cutting Spring configuration (CORS, global exception handling, ...)
```

Reference implementation: `triage` (see `TriageController`, `TriageService`, `TriageRepository`, `TriagePersistenceAdapter`).

### Dependency rules

- `domain/` never imports Spring Web, Spring Data/JPA, or anything under `application/` or `adapters/`. It only depends on the JDK and, where useful, Lombok.
- `application/` depends on `domain/`; `adapters/` depend on `application/` ports; nothing points back inward. The domain never depends on an adapter or on infrastructure.
- A class in `application/services/` implements the `usecases/` interfaces and depends on `ports/out/` interfaces — never directly on a JPA repository or an HTTP concern.
- Persistence classes in `adapters/outbound/<module>/` (`*JpaEntity`, `*JpaRepository`, `*PersistenceAdapter`, `*PersistenceMapper`) are package-private, all colocated in one package. Only the `application/ports/out/` interface they implement is public.
- `adapters/inbound/` is split across `controller/`, `dto/` and `mappers/` — different packages that need to call each other — so, unlike the outbound side, DTOs and mapper classes there must be `public`.
- Generic domain-level exceptions (e.g. `ResourceNotFoundException`) live in `domain/exception/`, since they're a domain concept that the infrastructure layer's exception handler catches — never the other way around.
- Cross-cutting infrastructure that isn't specific to one module lives in `br.com.sisa.infrastructure` (e.g. `infrastructure.config.WebConfig`, `infrastructure.config.exceptions.GlobalExceptionHandler`, `infrastructure.config.exceptions.ApiErrorResponse`).

## API versioning

- Routes are prefixed with the version in the URL: `/api/v{n}/...` (e.g. `/api/v1/triagens`). Each version's prefix is held in a `public final class ApiV{n}` (e.g. `ApiV1.PREFIX = "/api/v1"`) colocated in `adapters/inbound/controller/v{n}/`; controllers reference it in `@RequestMapping` instead of hardcoding the literal, and any other layer that needs to match on it (e.g. `SecurityConfig`) imports the constant rather than duplicating the string.
- Versioning is folder structure **within each technical type**, not a top-level split: `controller/v1`, `dto/v1`, `mappers/v1` — not `v1/controller`, `v1/dto`, `v1/mappers`. This keeps the primary split of `adapters/inbound/` by type (controller/dto/mappers, per the dependency rule above), with version as a secondary axis inside each.
  - Reason: a breaking change is expected to land on **one resource at a time** (see below), not the whole API at once. With type-first nesting, the bulk of controllers/DTOs stay in `v1` and only the ones that broke gain a `v2` sibling next to them. Version-first nesting (`v2/controller/`, `v2/dto/`, ...) would leave the new version's folders mostly empty except for the one resource that changed.
- If a resource needs a breaking change, introduce a new controller/DTO pair under the new version's package (e.g. `controller/v2/TriageController.java`, `dto/v2/TriageResponse.java`) instead of mutating the existing one; the old version keeps working until explicitly retired.

## Naming conventions

- **All identifiers are written in English** — classes, interfaces, methods, fields, parameters, local variables — including domain vocabulary. Even though SISA is a Brazilian healthcare system, code reads in English (e.g. `Triage`, `patientName`, `chiefComplaint`, `riskColor`, `arrivedAt`), independent of what language the frontend, UI copy, or medical terminology use.
- **Every identifier must be descriptive, never monosyllabic.** No single-letter or one-syllable names — `e`, `x`, `tmp`, `val`, `obj`, `arr`, loop counters like `i`/`j` are not acceptable. Prefer `patient`, `triageRepository`, `createdTriage` over `p`, `repo`, `t`.
  - The only names exempt from this are acronyms that are already fully descriptive on their own merit, not shortcuts of convenience: `id`, `url`, `uri`, `dto`.
- Booleans read as predicates: `isClassified`, `hasAllergy` — not bare flags like `flag` or `f`.
- Avoid generic catch-all nouns when a more specific one exists (`data`, `info`, `item`) and avoid redundant type suffixes (`triageObject`, `patientData`).

## Testing

- Domain services are unit-tested with a hand-written fake implementing the `port/out` interface — no Spring context needed (see `TriageServiceTest`).
- Web adapters are tested with `@WebMvcTest` and `@MockitoBean` on the input ports (see `TriageControllerTest`).

## Migrations (Flyway)

Local: `src/main/resources/db/migration/`

### Padrão de versionamento

Use timestamp completo até o minuto, para evitar conflito de versão entre desenvolvedores trabalhando em branches paralelas:

```
V{ano}{mes}{dia}{hora}{minuto}__{descricao_snake_case}.sql
```

- `ano`: 4 dígitos (ex: `2026`)
- `mes`, `dia`, `hora`, `minuto`: 2 dígitos cada, zero-padded
- Formato final: `V202608091732__create_pacientes_table.sql`
- Hora em UTC-3 (horário local do time) ou UTC, desde que seja consistente — o que importa é a ordem monotônica, não o fuso.

Gerar o timestamp:

```bash
date +V%Y%m%d%H%M
```

### Regras

- Nunca reutilize ou edite uma migration já aplicada em qualquer ambiente compartilhado (dev/homolog/prod). Crie uma nova migration para corrigir.
- Não use números sequenciais simples (`V1`, `V2`, ...) — é a causa mais comum de conflito quando duas branches criam a mesma versão.
- Descrição em `snake_case`, curta e no infinitivo/imperativo (`create_x_table`, `add_y_column`, `alter_z_index`).
