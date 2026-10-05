# SISA — Sistema Integrado de Senhas e Atendimento

Sistema de gestão de filas para postos de saúde: da **recepção** (emissão da ficha e da senha) à **triagem** (classificação de risco), com um **painel de chamadas em tempo real** para a sala de espera.

Projeto full-stack (monorepo) com foco em arquitetura limpa, API versionada e comunicação em tempo real.

## Funcionalidades

| Tela | Rota | O que faz |
|------|------|-----------|
| Recepção | `/recepcao` | Cadastra/reutiliza o paciente (por CPF) e emite a ficha de atendimento com uma senha de 3 dígitos por tipo de atendimento e dia |
| Triagem | `/triagem` | Localiza a ficha pela senha e registra a classificação de risco (cor, queixa principal, especialidade, profissional) |
| Painel de chamadas | `/call` | Tela para TV/monitor: chamar atual, próximo ou anterior; atualiza em tempo real via **SSE** |
| Totem | `/totem` | Tela de autoatendimento por especialidade |

Autenticação via **Auth0** (OIDC) com RBAC próprio no backend: o usuário é provisionado localmente pelo e-mail do token.

## Stack

- **Backend:** Java 21, Spring Boot 4, Spring Web, Spring Data JPA, Spring Security (OAuth2 Resource Server), Bean Validation, Flyway, Lombok
- **Frontend:** Angular 22 (standalone components, signals), SCSS, design system próprio
- **Banco:** PostgreSQL 16
- **Infra:** Docker, Docker Compose, nginx
- **Testes:** JUnit 5, Mockito, `@WebMvcTest`, Testcontainers

## Arquitetura

O backend segue **arquitetura hexagonal (ports & adapters)**, organizada em camadas técnicas:

```
br.com.sisa/
├── domain/          entidades, value objects e exceções — Java puro
├── application/
│   ├── usecases/    portas de entrada (uma interface por caso de uso)
│   ├── ports/out/   portas de saída (repositórios, publisher de eventos)
│   └── services/    implementações dos casos de uso
├── adapters/
│   ├── inbound/     controllers, DTOs e mappers REST (por versão: v1, v2...)
│   └── outbound/    persistência JPA (package-private) que implementa as portas
└── infrastructure/  segurança, CORS, tratamento global de erros
```

Decisões documentadas em [`backend/docs`](backend/docs):

- [Arquitetura em camadas](backend/docs/arquitetura-em-camadas.md)
- [Versionamento de API](backend/docs/versionamento-api.md) — versionamento por URI (`/api/v1/...`), com a versão como subpasta *dentro* de cada tipo
- Migrações Flyway com versão por timestamp (`V202608091732__...`) para evitar conflito entre branches

## API (v1)

Prefixo `/api/v1`.

| Método | Rota | Descrição |
|--------|------|-----------|
| `POST` | `/receptions` | Emite a ficha de atendimento |
| `GET` | `/receptions`, `/receptions/{id}`, `/receptions/by-code/{code}` | Consulta fichas |
| `POST` | `/triages` | Registra a triagem de uma ficha |
| `GET` | `/triages`, `/triages/{id}` | Consulta triagens |
| `GET` | `/service-types` | Lista os tipos de atendimento |
| `POST` | `/calleds/{serviceTypeCode}/current\|next\|previous` | Chama a senha atual, a próxima ou a anterior |
| `GET` | `/calleds/panel` | Stream SSE do painel de chamadas |
| `GET` | `/me` | Usuário autenticado e seus papéis |

Rotas de gestão — exigem login (token Auth0) e papel:

| Método | Rota | Papel | Descrição |
|--------|------|-------|-----------|
| `GET` | `/patients?query=&page=&size=` | admin, recepcao, enfermagem, medicina | Busca pacientes por nome ou CPF, paginado |
| `GET` | `/patients/{id}`, `/patients/by-cpf/{cpf}`, `/patients/{id}/visits` | idem | Consulta paciente e histórico de fichas |
| `POST` `PUT` | `/patients`, `/patients/{id}` | idem | Cadastra e edita paciente (CPF único, aceito com ou sem pontuação) |
| `GET` | `/users?query=&active=&page=&size=`, `/users/{id}` | admin | Lista e consulta usuários |
| `POST` `PUT` | `/users`, `/users/{id}` | admin | Pré-cadastra e edita usuário e papéis (login continua no Auth0) |
| `POST` | `/users/{id}/activate`, `/users/{id}/deactivate` | admin | Ativa e desativa a conta |
| `GET` | `/roles` | admin | Catálogo de papéis |
| `POST` `PUT` `DELETE` | `/service-types`, `/service-types/{id}` | admin | Gerencia tipos de atendimento (`GET` segue público) |

O primeiro administrador vem da variável `SISA_BOOTSTRAP_ADMIN_EMAILS` (e-mails separados por vírgula): quem entrar com um desses e-mails recebe o papel `admin` e passa a gerir as demais contas.

## Como rodar

Pré-requisitos: Docker e Docker Compose. Para rodar fora de container: Java 21 e Node.js 22+ com pnpm.

### Tudo com Docker Compose

```bash
cp .env.example .env
docker compose up -d --build
```

- Frontend: <http://localhost:4200> (nginx, com proxy de `/api/` para o backend)
- Backend: <http://localhost:8080>
- PostgreSQL: `localhost:5432` (`sisa`/`sisa`/`sisa` por padrão)

### Desenvolvimento local

```bash
docker compose up -d db          # só o banco

cd backend && ./mvnw spring-boot:run

cd frontend && cp .env.example .env && pnpm install && pnpm start
```

O backend lê `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `AUTH0_ISSUER_URI` e `AUTH0_AUDIENCE` (ver `backend/src/main/resources/application.yml`).

## Testes

```bash
cd backend && ./mvnw test
```

Requer Docker em execução: o teste de contexto sobe um PostgreSQL via Testcontainers e valida todas as migrações Flyway contra o mapeamento JPA. Os serviços são testados com fakes das portas (sem Spring) e os controllers com `@WebMvcTest`.

## Autor

**Jonathas Cardoso** — [GitHub](https://github.com/SEU-USUARIO)
