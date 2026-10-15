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

Autenticação própria por **e-mail e senha** com sessão em **cookie HttpOnly** e RBAC por setor (`recepcao`, `enfermagem`, `medicina`, `admin`). O totem e o painel da TV são públicos; recepção, triagem, chamadas e cadastros exigem login e papel. Veja [Autenticação](#autenticação).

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
| `GET` | `/clinic` | Dados da clínica da instalação (nome, CNPJ, CNES) |
| `POST` | `/calleds/{serviceTypeCode}/current\|next\|previous` | Chama a senha atual, a próxima ou a anterior (`next` aceita `?environmentId=`: de onde a pessoa é chamada) |
| `GET` | `/calleds/panel` | Stream SSE do painel de chamadas |
| `GET` | `/me` | Usuário da sessão e seus papéis (401 se ninguém entrou) |
| `POST` | `/auth/login`, `/auth/logout` | Entra (e-mail e senha) e sai |
| `POST` | `/auth/change-password` | Troca a própria senha |

Rotas protegidas — exigem sessão (cookie) e papel:

| Método | Rota | Papel | Descrição |
|--------|------|-------|-----------|
| `GET` | `/patients?query=&page=&size=` | admin, recepcao, enfermagem, medicina | Busca pacientes por nome ou CPF, paginado |
| `GET` | `/patients/{id}`, `/patients/by-cpf/{cpf}`, `/patients/{id}/visits` | idem | Consulta paciente e histórico de fichas |
| `POST` `PUT` | `/patients`, `/patients/{id}` | idem | Cadastra e edita paciente (CPF único, aceito com ou sem pontuação) |
| `GET` | `/users?query=&active=&page=&size=`, `/users/{id}` | admin | Lista e consulta usuários |
| `POST` `PUT` | `/users`, `/users/{id}` | admin | Cadastra (com senha provisória) e edita usuário e papéis |
| `POST` | `/users/{id}/activate`, `/users/{id}/deactivate` | admin | Ativa e desativa a conta |
| `POST` | `/users/{id}/reset-password` | admin | Define nova senha provisória (troca obrigatória no próximo acesso) |
| `GET` | `/roles` | admin | Catálogo de papéis |
| `POST` `PUT` `DELETE` | `/service-types`, `/service-types/{id}` | admin | Gerencia tipos de atendimento (`GET` segue público) |
| `GET` | `/environments`, `/environments/{id}`, `/environments/{id}/queue` | admin, recepcao, enfermagem, medicina | Ambientes e a fila de quem aguarda cada um (risco primeiro, depois chegada) |
| `POST` `PUT` `DELETE` | `/environments`, `/environments/{id}` | admin | Gerencia ambientes (recepção, consultórios, salas de coleta...); remover um que já recebeu chamadas é recusado, desative-o |
| `PUT` | `/clinic` | admin | Altera os dados da clínica |
| `POST` | `/visits/{id}/start`, `/visits/{id}/forward`, `/visits/{id}/finish` | admin, recepcao, enfermagem, medicina | Inicia o atendimento, encaminha para outro tipo de ambiente (`{"destination":"COLLECTION_ROOM"}`) ou finaliza |
| `GET` | `/visits/{id}/journey` | idem | Jornada da visita: cada passo, o ambiente e o tempo entre eles |

### Autenticação

- **Sessão no servidor, cookie no navegador.** O login cria uma sessão guardada no PostgreSQL (Spring Session JDBC); o navegador só recebe o cookie `SISA_SESSION`, `HttpOnly` e `SameSite=Lax` (e `Secure` em HTTPS, com `SESSION_COOKIE_SECURE=true`). O JavaScript nunca enxerga a sessão.
- **CSRF.** Requisições que alteram dados precisam devolver o cookie `XSRF-TOKEN` no cabeçalho `X-XSRF-TOKEN` (o Angular faz isso sozinho).
- **Mesma origem.** O navegador fala com a API na própria origem: o nginx faz isso no Docker e o `ng serve` usa um proxy (`BACKEND_URL` no `.env` do frontend). Por isso não há CORS.
- **Sempre atual.** O usuário é relido do banco a cada requisição: desativar a conta ou mudar papéis vale na hora, sem esperar a sessão expirar.
- **Senhas.** Guardadas só como hash bcrypt. O admin define uma senha provisória ao criar ou redefinir; a pessoa é obrigada a trocá-la no primeiro acesso. Depois de 5 senhas erradas para o mesmo e-mail e endereço, o login é bloqueado por 15 minutos.
- **Primeiro administrador.** Defina `SISA_BOOTSTRAP_ADMIN_EMAIL` e `SISA_BOOTSTRAP_ADMIN_PASSWORD` antes de subir o backend: a conta é criada (ou promovida, se já existir sem senha) com essa senha provisória. A senha de quem já escolheu a sua nunca é sobrescrita.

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

O backend lê `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `SISA_BOOTSTRAP_ADMIN_EMAIL`, `SISA_BOOTSTRAP_ADMIN_NAME`, `SISA_BOOTSTRAP_ADMIN_PASSWORD`, `SESSION_COOKIE_SECURE` e `SESSION_TIMEOUT` (ver `backend/src/main/resources/application.yml`). No `.env` do frontend, `BACKEND_URL` aponta o proxy do `ng serve` para o backend.

## Testes

```bash
cd backend && ./mvnw test
```

Requer Docker em execução: o teste de contexto sobe um PostgreSQL via Testcontainers e valida todas as migrações Flyway contra o mapeamento JPA. Os serviços são testados com fakes das portas (sem Spring) e os controllers com `@WebMvcTest`.

## Autor

**Jonathas Cardoso** — [GitHub](https://github.com/SEU-USUARIO)
