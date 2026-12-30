-- Contraturno: estrutura do banco (MySQL 8.0)
-- Ordem: usuario -> aluno -> aula, porque uma chave estrangeira
-- só pode apontar para uma tabela que já existe.
-- Todas as datas são gravadas em UTC. A tela converte para o fuso local.

-- Quem faz login no sistema.
CREATE TABLE usuario (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    nome       VARCHAR(120) NOT NULL,
    email      VARCHAR(255) NOT NULL,
    senha_hash VARCHAR(255) NOT NULL,
    perfil     ENUM('PROFESSOR', 'ALUNO') NOT NULL,
    criado_em  DATETIME     NOT NULL DEFAULT (UTC_TIMESTAMP()),

    PRIMARY KEY (id),
    CONSTRAINT uk_usuario_email UNIQUE (email)
);

-- A ficha de um aluno, mantida por um professor.
CREATE TABLE aluno (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    professor_id BIGINT       NOT NULL,
    usuario_id   BIGINT,                 -- vazio enquanto o aluno não tem login
    nome         VARCHAR(120) NOT NULL,
    email        VARCHAR(255),
    telefone     VARCHAR(20),
    ativo        BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em    DATETIME     NOT NULL DEFAULT (UTC_TIMESTAMP()),

    PRIMARY KEY (id),
    -- O mesmo login não pode ter duas fichas com o mesmo professor.
    CONSTRAINT uk_aluno_professor_usuario UNIQUE (professor_id, usuario_id),
    CONSTRAINT fk_aluno_professor FOREIGN KEY (professor_id) REFERENCES usuario (id),
    CONSTRAINT fk_aluno_usuario   FOREIGN KEY (usuario_id)   REFERENCES usuario (id)
);

-- Uma aula na agenda. O professor é encontrado através do aluno.
CREATE TABLE aula (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    aluno_id    BIGINT   NOT NULL,
    inicio      DATETIME NOT NULL,
    fim         DATETIME NOT NULL,
    status      ENUM('AGENDADA', 'REALIZADA', 'CANCELADA') NOT NULL DEFAULT 'AGENDADA',
    observacoes TEXT,

    PRIMARY KEY (id),
    -- Acelera a busca das aulas de um aluno em ordem de data.
    INDEX ix_aula_aluno_inicio (aluno_id, inicio),
    CONSTRAINT fk_aula_aluno   FOREIGN KEY (aluno_id) REFERENCES aluno (id),
    CONSTRAINT ck_aula_periodo CHECK (fim > inicio)
);
