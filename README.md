# Contraturno

Plataforma para professores particulares organizarem alunos e aulas.

**Status:** em desenvolvimento. O professor já cadastra alunos e organiza a agenda pelas telas.

## Tecnologias

- MySQL 8.0
- Java 21, Spring Boot 4, Spring Security (JWT) e JPA
- Angular 21

## Roteiro

- [x] Modelagem do banco
- [x] API com Spring Boot conectada ao banco
- [x] Cadastro de alunos
- [x] Login de professor e aluno
- [x] Agenda de aulas
- [x] Telas de login, cadastro e início
- [x] Telas de alunos e agenda
- [x] Criar o login do aluno pela tela
- [x] Editar aluno e trocar a senha pela tela
- [ ] Colocar no ar
- [ ] Plano de estudos, evolução com gráficos, mensalidades e chat

## Pastas

- `db`: criação e testes do banco.
- `backend`: a API em Java.
- `frontend`: as telas em Angular.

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

1. Em `backend`, copie `local.properties.exemplo` com o nome `local.properties` e preencha a senha do MySQL e a chave dos tokens.
2. Abra a pasta `backend` no IntelliJ e execute `ContraturnoApplication`.

Os testes usam o mesmo banco e desfazem os dados no final. Para rodá-los, execute `test` no painel do Maven.

## Como rodar as telas

Com a API ligada e o Node 22.12 ou mais novo da linha 22, na pasta `frontend`:

```bash
npm ci
npm start
```

Depois, abra `http://localhost:4200`. Use `npm test` para rodar os testes.

## Endereços da API

Fora o cadastro e o login, todos exigem o cabeçalho `Authorization: Bearer <token>`.

| Método e endereço | Quem usa | O que faz |
|---|---|---|
| `POST /auth/cadastro` | todos | cria um professor e devolve o token |
| `POST /auth/login` | todos | entra e devolve o token |
| `GET /auth/eu` | logados | dados de quem está logado |
| `PUT /auth/senha` | logados | troca a senha |
| `GET /alunos?somenteAtivos=true` | professor | lista os próprios alunos |
| `GET /alunos/{id}` | professor | mostra um aluno |
| `POST /alunos` | professor | cadastra |
| `PUT /alunos/{id}` | professor | edita |
| `PATCH /alunos/{id}/ativo` | professor | ativa ou desativa |
| `POST /alunos/{id}/login` | professor | cria o login do aluno |
| `GET /aulas?de=...&ate=...` | professor e aluno | agenda do período |
| `POST /aulas` | professor | agenda uma aula |
| `PUT /aulas/{id}` | professor | muda aluno, horário ou observações |
| `PATCH /aulas/{id}/status` | professor | marca como agendada, realizada ou cancelada |

## Regras principais

- Cada professor acessa somente os próprios alunos e aulas.
- O aluno vê somente as próprias aulas, sem as observações do professor.
- Um professor não pode ter duas aulas no mesmo horário. Aulas canceladas liberam o horário.
- Datas entram e saem em UTC.
