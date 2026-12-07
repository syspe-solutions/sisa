# SISA — Sistema Integrado de Senhas e Atendimento

**Gestão de filas para unidades de saúde: do totem e da recepção à triagem, ao consultório e ao painel de chamadas em tempo real na TV da sala de espera.**

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4-6DB33F?logo=springboot&logoColor=white)
![Angular](https://img.shields.io/badge/Angular-22-DD0031?logo=angular&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)
![Arquitetura](https://img.shields.io/badge/arquitetura-hexagonal-8A2BE2)

![SISA](frontend/public/banner.png)

<!-- TODO: adicionar GIF do painel de chamadas recebendo uma senha em tempo real -->

---

## O problema

Em postos de saúde e clínicas, a fila ainda é controlada no grito, em papel ou em planilha. O paciente não sabe quando será chamado, a classificação de risco não muda a ordem de atendimento e ninguém sabe quanto tempo cada etapa leva.

## A solução

| Tela | Rota | O que faz |
|------|------|-----------|
| **Totem** | `/totem` | Autoatendimento: o paciente escolhe a especialidade e imprime a ficha com a senha |
| **Recepção** | `/recepcao` | Cadastra ou reutiliza o paciente (por CPF) e emite a ficha com senha de 3 dígitos por tipo de atendimento e dia |
| **Triagem** | `/triagem` | Localiza a ficha pela senha e registra a classificação de risco (cor, queixa, especialidade, profissional) |
| **Chamadas** | balcão e médico | Filas separadas por ambiente, com **risco primeiro e depois ordem de chegada** |
| **Painel da TV** | `/call` | Mostra a senha chamada com sino, leitura em voz alta e destaque, atualizado em tempo real via **SSE** |
| **Jornada da visita** | — | Cada passo do atendimento (recepção, triagem, consultório, coleta) com o tempo entre eles |
| **Documentos médicos** | — | Receitas, atestados e declarações de comparecimento em **PDF**, restritos a médicos e administradores |
| **Gestão** | — | Pacientes, usuários e papéis, tipos de atendimento, ambientes e dados da unidade (nome, CNPJ, CNES) |

## Arquitetura

```mermaid
flowchart LR
    TV["Painel da TV"] -- "SSE" --> API
    Totem & Rec["Recepção / Triagem / Consultório"] -- "REST /api/v1<br/>cookie HttpOnly + CSRF" --> NG["nginx<br/>(mesma origem)"] --> API
    subgraph API["Backend Spring Boot (hexagonal)"]
        direction TB
        IN["adapters/inbound<br/>controllers v1"] --> UC["application<br/>casos de uso + portas"]
        UC --> D["domain<br/>Java puro"]
        UC --> OUT["adapters/outbound<br/>JPA · PDF · eventos"]
    end
    OUT --> PG[("PostgreSQL 16<br/>Flyway + Spring Session")]
```

O backend segue **ports & adapters**:

```
br.com.sisa/
├── domain/          entidades, value objects e exceções — Java puro
├── application/
│   ├── usecases/    portas de entrada (uma interface por caso de uso)
│   ├── ports/out/   portas de saída (repositórios, publisher de eventos, renderizador de PDF)
│   └── services/    implementações dos casos de uso
├── adapters/
│   ├── inbound/     controllers, DTOs e mappers REST (por versão: v1, v2...)
│   └── outbound/    persistência JPA (package-private), PDF (Thymeleaf + OpenHTMLtoPDF)
└── infrastructure/  segurança, tratamento global de erros
```

**Decisões de engenharia:**

| Decisão | Por quê |
|---|---|
| Arquitetura hexagonal com domínio em Java puro | Regras de fila e prioridade testáveis sem Spring e sem banco |
| **SSE** em vez de polling no painel | A TV recebe a chamada na hora, com uma conexão só e sem WebSocket |
| API versionada por URI (`/api/v1`) | Clientes antigos (totens, TVs) continuam funcionando quando a API evolui |
| Sessão no servidor com cookie `HttpOnly` e CSRF | O JavaScript nunca toca na credencial. Desativar uma conta vale na hora |
| Mesma origem via nginx | Sem CORS para configurar ou errar |
| Migrações Flyway versionadas por timestamp | Sem conflito de versão entre branches |
| PDF atrás de uma porta (`PdfRenderer`) | O gerador pode ser trocado sem tocar nos casos de uso |

Decisões detalhadas em [`backend/docs`](backend/docs): [arquitetura em camadas](backend/docs/arquitetura-em-camadas.md) e [versionamento de API](backend/docs/versionamento-api.md).

## Stack

- **Backend:** Java 21, Spring Boot 4 (Web, Data JPA, Security, Session JDBC), Bean Validation, Flyway, Thymeleaf + OpenHTMLtoPDF, Lombok
- **Frontend:** Angular 22 (standalone components, signals, rotas lazy por layout), SCSS com design system próprio
- **Banco:** PostgreSQL 16
- **Infra:** Docker, Docker Compose, nginx
- **Testes:** JUnit 5, Mockito, `@WebMvcTest`, Testcontainers

## Como rodar

Pré-requisito: Docker e Docker Compose. Para rodar fora de container: Java 21 e Node.js 22+ com pnpm.

```bash
cp .env.example .env
docker compose up -d --build
```

- Frontend: <http://localhost:4200> (nginx, com proxy de `/api/` para o backend)
- Backend: <http://localhost:8080>
- PostgreSQL: `localhost:5432` (`sisa`/`sisa`/`sisa` por padrão)

Defina `SISA_BOOTSTRAP_ADMIN_EMAIL` e `SISA_BOOTSTRAP_ADMIN_PASSWORD` antes de subir para criar o primeiro administrador.

### Desenvolvimento local

```bash
docker compose up -d db          # só o banco

cd backend && ./mvnw spring-boot:run

cd frontend && cp .env.example .env && pnpm install && pnpm start
```

O backend lê `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `SISA_BOOTSTRAP_ADMIN_EMAIL`, `SISA_BOOTSTRAP_ADMIN_NAME`, `SISA_BOOTSTRAP_ADMIN_PASSWORD`, `SESSION_COOKIE_SECURE` e `SESSION_TIMEOUT` (ver `backend/src/main/resources/application.yml`). No `.env` do frontend, `BACKEND_URL` aponta o proxy do `ng serve` para o backend.

## Testes

```bash
cd backend && ./mvnw test        # requer Docker em execução
cd frontend && pnpm test
```

O teste de contexto sobe um PostgreSQL via **Testcontainers** e valida todas as migrações Flyway contra o mapeamento JPA. Os serviços são testados com fakes das portas (sem Spring), os controllers com `@WebMvcTest`, e a geração de PDF dos documentos médicos tem cobertura própria.

## Autenticação

- **Sessão no servidor, cookie no navegador.** O login cria uma sessão guardada no PostgreSQL (Spring Session JDBC). O navegador só recebe o cookie `SISA_SESSION`, `HttpOnly` e `SameSite=Lax` (e `Secure` em HTTPS, com `SESSION_COOKIE_SECURE=true`).
- **CSRF.** Requisições que alteram dados devolvem o cookie `XSRF-TOKEN` no cabeçalho `X-XSRF-TOKEN` (o Angular faz isso sozinho).
- **Sempre atual.** O usuário é relido do banco a cada requisição: desativar a conta ou mudar papéis vale na hora.
- **Senhas.** Hash bcrypt. Senha provisória definida pelo admin, com troca obrigatória no primeiro acesso. Depois de 5 tentativas erradas para o mesmo e-mail e endereço, o login fica bloqueado por 15 minutos.
- **Papéis (RBAC por setor):** `recepcao`, `enfermagem`, `medicina` e `admin`. O totem e o painel da TV são públicos; o resto exige login e papel.
- **Primeiro administrador.** Criado (ou promovido) a partir de `SISA_BOOTSTRAP_ADMIN_EMAIL` e `SISA_BOOTSTRAP_ADMIN_PASSWORD`. A senha de quem já escolheu a sua nunca é sobrescrita.

## API (v1)

<details>
<summary>Rotas públicas e de atendimento</summary>

Prefixo `/api/v1`.

| Método | Rota | Descrição |
|--------|------|-----------|
| `POST` | `/receptions` | Emite a ficha de atendimento |
| `GET` | `/receptions`, `/receptions/{id}`, `/receptions/by-code/{code}` | Consulta fichas |
| `POST` | `/tickets` | Emite a ficha pelo totem |
| `POST` | `/triages` | Registra a triagem de uma ficha |
| `GET` | `/triages`, `/triages/{id}` | Consulta triagens |
| `GET` | `/service-types` | Lista os tipos de atendimento |
| `GET` | `/clinic` | Dados da unidade (nome, CNPJ, CNES) |
| `POST` | `/calleds/{serviceTypeCode}/current\|next\|previous` | Chama a senha atual, a próxima ou a anterior (`next` aceita `?environmentId=`) |
| `GET` | `/calleds/panel` | Stream SSE do painel de chamadas |
| `GET` | `/me` | Usuário da sessão e seus papéis (401 se ninguém entrou) |
| `POST` | `/auth/login`, `/auth/logout` | Entra (e-mail e senha) e sai |
| `POST` | `/auth/change-password` | Troca a própria senha |

</details>

<details>
<summary>Rotas protegidas (exigem sessão e papel)</summary>

| Método | Rota | Papel | Descrição |
|--------|------|-------|-----------|
| `GET` | `/patients?query=&page=&size=` | admin, recepcao, enfermagem, medicina | Busca pacientes por nome ou CPF, paginado |
| `GET` | `/patients/{id}`, `/patients/by-cpf/{cpf}`, `/patients/{id}/visits` | idem | Consulta paciente e histórico de fichas |
| `POST` `PUT` | `/patients`, `/patients/{id}` | idem | Cadastra e edita paciente (CPF único, com ou sem pontuação) |
| `GET` | `/users?query=&active=&page=&size=`, `/users/{id}` | admin | Lista e consulta usuários |
| `POST` `PUT` | `/users`, `/users/{id}` | admin | Cadastra (com senha provisória) e edita usuário e papéis |
| `POST` | `/users/{id}/activate`, `/users/{id}/deactivate` | admin | Ativa e desativa a conta |
| `POST` | `/users/{id}/reset-password` | admin | Define nova senha provisória |
| `GET` | `/roles` | admin | Catálogo de papéis |
| `POST` `PUT` `DELETE` | `/service-types`, `/service-types/{id}` | admin | Gerencia tipos de atendimento (`GET` segue público) |
| `GET` | `/environments`, `/environments/{id}`, `/environments/{id}/queue` | admin, recepcao, enfermagem, medicina | Ambientes e a fila de cada um (risco primeiro, depois chegada) |
| `POST` `PUT` `DELETE` | `/environments`, `/environments/{id}` | admin | Gerencia ambientes; remover um que já recebeu chamadas é recusado, desative-o |
| `PUT` | `/clinic` | admin | Altera os dados da unidade |
| `POST` | `/visits/{id}/start`, `/visits/{id}/forward`, `/visits/{id}/finish` | admin, recepcao, enfermagem, medicina | Inicia, encaminha (`{"destination":"COLLECTION_ROOM"}`) ou finaliza o atendimento |
| `GET` | `/visits/{id}/journey` | idem | Jornada da visita: cada passo, o ambiente e o tempo entre eles |
| — | `/prescriptions`, `/medical-certificates`, `/attendance-declarations` | medicina, admin | Receitas, atestados e declarações de comparecimento, com geração de PDF |

</details>

## Próximos passos

- [ ] Indicadores de tempo médio de espera por etapa e por especialidade
- [ ] Notificação ao paciente por WhatsApp quando a senha estiver próxima
- [ ] Instalação multiunidade

---

Desenvolvido por **[SysPE Solutions](https://syspe.solutions)** · [Jonathas Cardoso](https://github.com/JonathasSC)

Gerencia uma clínica, laboratório ou unidade de saúde e quer ver o SISA funcionando? Entre em contato pelo [site](https://syspe.solutions).
