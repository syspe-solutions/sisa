# CLAUDE.md

Guia de contexto para o Claude Code ao trabalhar neste repositório (backend SISA).

# SISA Backend

Spring Boot 4 / Java 21 REST API following **hexagonal architecture (ports & adapters)**, exposed as a versioned API.

## Module layout

Each bounded-context module lives under `br.com.sisa.<module>` with this internal shape:

```
<module>/
├── domain/
│   ├── model/        entities and value objects — plain Java, no framework annotations
│   ├── port/in/       input ports: one interface per use case (e.g. CriarTriagemUseCase)
│   ├── port/out/      output ports: interfaces the domain needs from the outside (repositories, gateways)
│   ├── service/        use case implementations (@Service), depend only on ports
│   └── exception/      domain-specific exceptions
└── adapter/
    ├── in/web/v{n}/     REST controllers + request/response DTOs + mapper (driving adapter)
    └── out/persistence/ JPA entities + Spring Data repositories + persistence adapter (driven adapter)
```

Reference implementation: `triage/` (see `TriageController`, `TriageService`, `TriageRepository`, `TriagePersistenceAdapter`).

### Dependency rules

- `domain/` never imports Spring Web, Spring Data/JPA, or anything under `adapter/`. It only depends on the JDK and, where useful, Lombok.
- Adapters depend on domain ports; the domain never depends on an adapter.
- A `service` implements the `port/in` interfaces and depends on `port/out` interfaces — never directly on a JPA repository or an HTTP concern.
- Persistence classes (`*JpaEntity`, `*JpaRepository`, `*PersistenceAdapter`, `*PersistenceMapper`) are package-private. Only the `port/out` interface they implement is public.
- Web DTOs and mappers are package-private to their `adapter.in.web.v{n}` package; only the `@RestController` and the DTOs it returns are meant to be used outside.
- Cross-cutting infrastructure that isn't specific to one module lives in `br.com.sisa.shared` (e.g. `shared.exception.ResourceNotFoundException`, `shared.web.GlobalExceptionHandler`, `shared.web.ApiErrorResponse`).

## API versioning

- Routes are prefixed with the version in the URL: `/api/v{n}/...` (e.g. `/api/v1/triagens`).
- The controller's package mirrors the version (`adapter.in.web.v1`, `adapter.in.web.v2`, ...).
- A breaking change to a resource's contract gets a new version package instead of mutating the existing one; the old version keeps working until explicitly retired.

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
