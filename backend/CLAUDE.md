# CLAUDE.md

Guia de contexto para o Claude Code ao trabalhar neste repositório (backend SISA).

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
