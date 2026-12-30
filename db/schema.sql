-- Contraturno: estrutura do banco (PostgreSQL)
-- Ordem: usuario -> aluno -> aula, porque uma chave estrangeira
-- só pode apontar para uma tabela que já existe.

-- Quem faz login no sistema.
CREATE TABLE usuario (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome       VARCHAR(120) NOT NULL,
    email      VARCHAR(255) NOT NULL,
    senha_hash VARCHAR(255) NOT NULL,
    perfil     VARCHAR(20)  NOT NULL,
    criado_em  TIMESTAMPTZ  NOT NULL DEFAULT now(),

    CONSTRAINT uk_usuario_email  UNIQUE (email),
    CONSTRAINT ck_usuario_perfil CHECK (perfil IN ('PROFESSOR', 'ALUNO'))
);

-- A ficha de um aluno, mantida por um professor.
CREATE TABLE aluno (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    professor_id BIGINT       NOT NULL,
    usuario_id   BIGINT,                 -- vazio enquanto o aluno não tem login
    nome         VARCHAR(120) NOT NULL,
    email        VARCHAR(255),
    telefone     VARCHAR(20),
    ativo        BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em    TIMESTAMPTZ  NOT NULL DEFAULT now(),

    CONSTRAINT fk_aluno_professor FOREIGN KEY (professor_id) REFERENCES usuario (id),
    CONSTRAINT fk_aluno_usuario   FOREIGN KEY (usuario_id)   REFERENCES usuario (id),
    -- O mesmo login não pode ter duas fichas com o mesmo professor.
    CONSTRAINT uk_aluno_professor_usuario UNIQUE (professor_id, usuario_id)
);

-- Uma aula na agenda. O professor é encontrado através do aluno.
CREATE TABLE aula (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    aluno_id    BIGINT      NOT NULL,
    inicio      TIMESTAMPTZ NOT NULL,
    fim         TIMESTAMPTZ NOT NULL,
    status      VARCHAR(20) NOT NULL DEFAULT 'AGENDADA',
    observacoes TEXT,

    CONSTRAINT fk_aula_aluno   FOREIGN KEY (aluno_id) REFERENCES aluno (id),
    CONSTRAINT ck_aula_periodo CHECK (fim > inicio),
    CONSTRAINT ck_aula_status  CHECK (status IN ('AGENDADA', 'REALIZADA', 'CANCELADA'))
);

-- O PostgreSQL não cria índice para chave estrangeira automaticamente.
-- Este acelera a busca das aulas de um aluno em ordem de data.
CREATE INDEX ix_aula_aluno_inicio ON aula (aluno_id, inicio);
