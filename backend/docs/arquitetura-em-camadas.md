# Arquitetura em camadas — Backend SISA

O backend segue uma arquitetura em camadas inspirada em **ports & adapters (hexagonal)**: o domínio fica isolado no centro, a camada de aplicação define portas (interfaces) de entrada e saída, e os adaptadores concretos (web, JPA) ficam nas bordas. O código é organizado por **camada técnica** em `br.com.sisa`, e cada camada é subdividida por **módulo de contexto** (`triage`, `account`, `patient`, ...) onde faz sentido.

> Referência viva: módulos `triage` e `reception` são implementações completas de ponta a ponta (ex.: `ReceptionController` → `VisitService` → `VisitPersistenceAdapter`). O módulo `account` ainda tem apenas as entidades JPA (`adapters/outbound/`) — domínio, portas e casos de uso ainda não foram extraídos para ele. O módulo `patient` tem domínio + porta + adapter, mas nenhum caso de uso ou controller próprio: é usado internamente pelo `reception` (find-or-create de paciente por CPF no check-in).

## Visão geral do fluxo

```
HTTP request
    │
    ▼
adapters/inbound/controller  (driving adapter)
    │  usa dto + mappers para traduzir HTTP <-> Command
    ▼
application/usecases         (input ports — interfaces)
    │  implementadas por
    ▼
application/services          (@Service — orquestra o caso de uso)
    │  depende de
    ▼
application/ports/out          (output ports — interfaces)
    │  implementadas por
    ▼
adapters/outbound/<module>    (driven adapter — JPA)
    │
    ▼
Banco de dados
```

O `domain/` não aparece nas pontas: ele é o tipo que trafega entre `application` e `adapters`, sem depender de nenhuma delas.

## Camadas e seus elementos

### 1. `domain/`

Java puro, sem anotações de framework (Spring Web, Spring Data/JPA). Não importa nada de `application/` ou `adapters/`.

| Elemento | Papel | Exemplo |
|---|---|---|
| Entidades / value objects | Regras e invariantes do negócio | `domain/triage/Triage.java`, `domain/reception/Visit.java`, `domain/reception/ServiceType.java` (record — value de referência sem lógica) |
| Exceções de domínio específicas de módulo | Erros que só fazem sentido dentro daquele contexto | `domain/triage/TriageNotFoundException.java`, `domain/reception/VisitNotFoundException.java`, `domain/reception/ServiceTypeNotFoundException.java` |
| Exceções de domínio genéricas | Conceito de domínio compartilhado entre módulos, capturado pela camada de infraestrutura | `domain/exception/ResourceNotFoundException.java` |

`Triage` e `Visit` são criados via factory methods estáticos com significado de negócio (`Triage.classify`/`restore`, `Visit.checkIn`/`restore`) com builder privado — não há setters públicos, o objeto nasce sempre válido. Entidades de referência sem comportamento próprio (`ServiceType`) usam `record` em vez desse padrão de builder.

`Visit` referencia `Patient` e `ServiceType` só por `UUID` (`patientId`, `serviceTypeId`) — agregados diferentes não se embutem uns nos outros no domínio, só se relacionam por identidade.

### 2. `application/`

Depende apenas de `domain/`. Nunca depende de `adapters/` nem conhece Spring Web/JPA diretamente (além da anotação `@Service`, que é infraestrutura mínima de injeção de dependência).

| Elemento | Papel | Exemplo |
|---|---|---|
| `usecases/<module>/` — **input ports** | Uma interface por caso de uso, o contrato que o mundo externo (controller) invoca | `CreateTriageUseCase`, `FindTriageUseCase`, `ListTriagesUseCase` |
| `usecases/<module>/commands/` | Records de comando — dados de entrada de um caso de uso, já traduzidos do DTO HTTP | `CreateTriageCommand` |
| `ports/out/` — **output ports** | Interfaces que a aplicação precisa do mundo externo (repositórios, gateways), implementadas pelos adapters outbound | `TriageRepository` (interface) |
| `services/` | Implementação dos input ports (`@Service`); orquestra a lógica, depende só de `ports/out/` | `TriageService implements CreateTriageUseCase, FindTriageUseCase, ListTriagesUseCase` |

Um `*Service` nunca depende diretamente de um `*JpaRepository` ou de qualquer detalhe HTTP — só enxerga a interface de `ports/out/`.

### 3. `adapters/`

#### 3.1 `adapters/inbound/` — driving adapters (o mundo chama a aplicação)

Diferente do lado outbound, aqui as classes precisam ser **públicas**, pois `controller/`, `dto/` e `mappers/` são pacotes distintos que precisam se chamar.

| Elemento | Papel | Exemplo |
|---|---|---|
| `controller/v{n}/` | Controllers REST — recebem HTTP, chamam os input ports (`usecases/`) | `TriageController` (`/api/v1/triages`), `ReceptionController` (`/api/v1/receptions`), `ServiceTypeController` (`/api/v1/service-types`) |
| `dto/v{n}/` | Request/response da API — o contrato HTTP, independente do domínio | `CreateTriageRequest`, `TriageResponse`, `CreateReceptionRequest`, `VisitResponse` |
| `mappers/v{n}/` | Tradução DTO ↔ Command/domínio | `TriageWebMapper` (`toCommand`, `toResponse`), `ReceptionWebMapper` |

Cada tipo (`controller/`, `dto/`, `mappers/`) tem uma subpasta por versão de API — ver [versionamento-api.md](./versionamento-api.md).

O controller nunca manipula entidade JPA nem conhece `adapters/outbound/`; ele só conversa com `usecases/` e `domain/` (o tipo de retorno).

#### 3.2 `adapters/outbound/<module>/` — driven adapters (a aplicação chama o mundo)

Todas as classes de persistência ficam **pacote-privadas** e colocadas no mesmo pacote — só a interface de `application/ports/out/` que elas implementam é pública.

| Elemento | Papel | Exemplo |
|---|---|---|
| `*JpaEntity` | Entidade JPA — mapeamento de tabela, não é o objeto de domínio | `TriageJpaEntity`, `UserJpaEntity`, `PatientJpaEntity`, `VisitJpaEntity`, `ServiceTypeJpaEntity` |
| `*JpaRepository` | Interface Spring Data | `TriageJpaRepository`, `VisitJpaRepository` (tem `countByServiceTypeIdAndArrivedAtBetween`, usado para calcular a sequência diária do código de chamada) |
| `*PersistenceAdapter` | Implementa a output port (`application/ports/out/`), traduz domínio ↔ entidade via o mapper e delega ao `*JpaRepository` | `TriagePersistenceAdapter implements TriageRepository`, `VisitPersistenceAdapter implements VisitRepository` |
| `*PersistenceMapper` | Tradução entidade JPA ↔ objeto de domínio | `TriagePersistenceMapper`, `VisitPersistenceMapper` |

### 4. `infrastructure/`

Configuração transversal que não é específica de um módulo.

| Elemento | Papel | Exemplo |
|---|---|---|
| `config/` | Configuração Spring cross-cutting (CORS, etc.) | `WebConfig` |
| `config/exceptions/` | Handler global de exceções — captura exceções de `domain/exception/`, nunca o contrário | `GlobalExceptionHandler`, `ApiErrorResponse` |

## Regras de dependência (resumo)

```
domain            → (nada; só JDK + Lombok)
application       → domain
adapters          → application (ports) ; nunca o inverso
infrastructure    → cross-cutting, referenciado pelo Spring, não pelas outras camadas
```

- Nada aponta "para dentro" do domínio; o domínio nunca importa Spring Web, Spring Data/JPA, nem nada de `application/` ou `adapters/`.
- `application/services/` implementa as interfaces de `usecases/` e depende de `ports/out/` — nunca de um `*JpaRepository` ou de uma preocupação HTTP diretamente.
- Exceções genéricas de domínio (`ResourceNotFoundException`) moram em `domain/exception/` porque são um conceito de domínio; é a camada de infraestrutura (`GlobalExceptionHandler`) que as captura — a dependência vai de fora para dentro, nunca o contrário.

## Versionamento de API

Documentado separadamente em [versionamento-api.md](./versionamento-api.md): tipo de implementação (URI path versioning), o prefixo centralizado (`ApiV{n}.PREFIX`) e a estrutura de pastas por versão dentro de `adapters/inbound/`.

## Testes por camada

- **`application/services/`**: teste unitário com fake escrito à mão implementando a interface de `ports/out/` — sem contexto Spring (ex.: `TriageServiceTest`).
- **`adapters/inbound/controller/`**: `@WebMvcTest` com `@MockitoBean` nos input ports (ex.: `TriageControllerTest`).

## Estado atual por módulo

| Módulo | `domain/` | `application/usecases` | `application/ports/out` | `application/services` | `adapters/inbound` | `adapters/outbound` |
|---|---|---|---|---|---|---|
| `triage` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `reception` | ✅ (`Visit`, `ServiceType`) | ✅ | ✅ | ✅ (`VisitService`, `ServiceTypeQueryService`) | ✅ (`ReceptionController`, `ServiceTypeController`) | ✅ |
| `patient` | ✅ (`Patient`) | — | ✅ (`PatientRepository`) | — | — | ✅ |
| `account` | — | — | — | — | — | ✅ (`UserJpaEntity`, `RoleJpaEntity`, `SectorJpaEntity`, `HierarchyJpaEntity`, `UserRoleJpaEntity`) |

`account` hoje só tem o mapeamento de tabela; ainda não tem domínio, portas nem casos de uso. `patient` tem domínio e porta de saída, mas nenhum caso de uso/controller próprio — foi extraído como pré-requisito do `reception` (find-or-create de paciente por CPF no check-in), não como um módulo com API própria.

### `reception` — check-in de atendimento (Visit)

Modela o fluxo real da recepção: o paciente é identificado por CPF (reaproveita cadastro existente ou cria um novo via `PatientRepository`) e recebe uma ficha (`Visit`) vinculada a um tipo de atendimento (`ServiceType` — ex. `CG`/Clínico Geral, `ORT`/Ortopedia, `PREF`/Preferencial, tabela `service_types` semeada por migration). O `callCode` (ex. `CG001`) é `{code do ServiceType}{sequência de 3 dígitos}`, reiniciada por dia e por tipo de serviço — calculada por contagem de `visits` do dia (`VisitRepository.countByServiceTypeAndDate`) e protegida por um índice único `(service_type_id, call_code, date(arrived_at))`; em colisão rara (duas recepções simultâneas), `VisitService` recalcula e tenta de novo (até 3 vezes). `arrivedAt` é sempre gerado no servidor no momento do check-in — não é um campo aceito no request.

- `POST /api/v1/receptions` — abre o atendimento (check-in).
- `GET /api/v1/receptions/{id}` e `GET /api/v1/receptions` — consulta.
- `GET /api/v1/service-types` — lista os tipos de ficha disponíveis, para o formulário da recepção.
