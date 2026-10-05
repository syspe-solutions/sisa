# Versionamento de API — Backend SISA

**Tipo de implementação: versionamento por URI (URI path versioning).** A versão é parte do caminho da rota (`/api/v{n}/...`), não um header customizado (`X-API-Version`), nem query param (`?version=1`), nem content negotiation via `Accept` (`application/vnd.sisa.v1+json`). É a estratégia mais simples de operar e depurar (a versão é visível na própria URL, em log, no client, no navegador) e a mais comum em APIs REST públicas — trade-off aceito: não dá pra versionar por recurso dentro da mesma URL, mas isso não é um requisito aqui.

## Rotas

Rotas prefixadas com a versão na URL: `/api/v{n}/...` (ex.: `/api/v1/triages`, `/api/v1/receptions`).

## Prefixo centralizado

Cada versão tem uma classe `public final class ApiV{n}` colocada em `adapters/inbound/controller/v{n}/`, com uma constante `PREFIX`:

```java
public final class ApiV1 {
    public static final String PREFIX = "/api/v1";
    private ApiV1() {}
}
```

Controllers usam `@RequestMapping(ApiV1.PREFIX + "/triages")` em vez do literal `"/api/v1/triages"`. Qualquer outra camada que precise casar com o prefixo (ex.: `SecurityConfig`, ao liberar rotas públicas; `URI.create(...)` no `Location` de um `201 Created`) importa a constante em vez de duplicar a string.

## Estrutura de pastas: versão dentro do tipo, não o inverso

`adapters/inbound/` já se divide primeiro por **tipo técnico** (`controller/`, `dto/`, `mappers/` — pacotes distintos que precisam se chamar entre si; ver [arquitetura-em-camadas.md](./arquitetura-em-camadas.md)). A versão entra como uma subdivisão *dentro* de cada tipo:

```
adapters/inbound/
├── controller/
│   ├── v1/   TriageController, ReceptionController, ApiV1, ...
│   └── v2/   (só o que quebrou)
├── dto/
│   ├── v1/   TriageResponse, CreateTriageRequest, ...
│   └── v2/   (só o que quebrou)
└── mappers/
    ├── v1/   TriageWebMapper, ReceptionWebMapper, ...
    └── v2/   (só o que quebrou)
```

### Por que não o inverso (`v1/controller`, `v1/dto`, `v1/mappers`)

Foi cogitada a alternativa de versão como divisão de topo, com o tipo técnico por dentro — e descartada. Razão: uma mudança quebra-compatibilidade tende a afetar **um recurso por vez**, não a API inteira de uma vez. Com versão como divisão de topo, a pasta `v2/` nasceria quase vazia (só o controller/DTO do recurso que mudou), enquanto todo o resto continuaria em `v1/` — estrutura estranha de navegar, e sem ganho real (não existe cenário aqui de "aposentar uma versão inteira de uma vez só", que é a única vantagem desse formato). Com tipo como divisão de topo, o crescimento é orgânico: a maioria dos arquivos permanece em `v1/`, e só o que efetivamente mudou ganha um `v2/` ao lado, dentro do mesmo pacote de tipo — consistente com o resto do código, que já divide primeiro por camada/tipo técnico e só depois por variação (módulo, versão).

## Regra de evolução

Uma mudança quebra-compatibilidade em um recurso ganha um novo par controller/DTO na pasta da nova versão (ex.: `controller/v2/TriageController.java`, `dto/v2/TriageResponse.java`), sem tocar no par existente; a versão antiga continua funcionando até ser explicitamente descontinuada.
