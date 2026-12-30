# Contraturno

Plataforma para professores particulares organizarem alunos e aulas.

**Status:** em desenvolvimento. Etapa atual: API conectada ao banco.

## Tecnologias

- MySQL 8.0
- Java 21, Spring Boot 4 e JPA
- Angular (planejado)

## Roteiro

- [x] Modelagem do banco
- [x] API com Spring Boot conectada ao banco
- [ ] Cadastro de alunos
- [ ] Login de professor e aluno
- [ ] Agenda de aulas
- [ ] Telas em Angular
- [ ] Plano de estudos, evolução com gráficos, mensalidades e chat

## Modelo de dados

```mermaid
erDiagram
    usuario ||--o{ aluno : "professor mantém ficha"
    usuario |o--o{ aluno : "login do aluno (opcional)"
    aluno ||--o{ aula : "tem"
```

- `usuario`: quem faz login, como professor ou aluno.
- `aluno`: a ficha que um professor mantém. Pode existir antes de o aluno ter login.
- `aula`: um horário na agenda de um aluno.

## Como rodar o banco

Com o MySQL 8.0 instalado, na pasta do projeto:

```bash
mysql -u root -p -e "CREATE DATABASE contraturno CHARACTER SET utf8mb4"
mysql -u root -p contraturno -e "source db/schema.sql"
mysql -u root -p contraturno -e "source db/testes.sql"
```

O último comando deve mostrar seis linhas com `OK`. Os dados de teste são desfeitos no final.

## Como rodar a API

Com o JDK 21 e o banco criado:

1. Em `backend`, copie `local.properties.exemplo` com o nome `local.properties` e preencha a senha do MySQL.
2. Abra a pasta `backend` no IntelliJ e execute `ContraturnoApplication`.
