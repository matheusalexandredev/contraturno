-- Testa as regras do schema.sql. Pode rodar quantas vezes quiser:
-- o ROLLBACK desfaz todos os dados inseridos.
-- Se alguma regra não funcionar, o script para com "FALHOU".

DROP PROCEDURE IF EXISTS testar_regras;

DELIMITER $$

CREATE PROCEDURE testar_regras()
BEGIN
    DECLARE v_professor BIGINT;
    DECLARE v_login     BIGINT;
    DECLARE v_aluno     BIGINT;
    DECLARE v_erro      INT DEFAULT 0;

    -- Qualquer erro inesperado desfaz tudo e aparece na tela.
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    -- Casos que devem funcionar
    INSERT INTO usuario (nome, email, senha_hash, perfil)
    VALUES ('Professora Teste', 'prof@teste.local', 'hash-de-teste', 'PROFESSOR');
    SET v_professor = LAST_INSERT_ID();

    INSERT INTO usuario (nome, email, senha_hash, perfil)
    VALUES ('Aluno Teste', 'aluno@teste.local', 'hash-de-teste', 'ALUNO');
    SET v_login = LAST_INSERT_ID();

    INSERT INTO aluno (professor_id, nome)
    VALUES (v_professor, 'Aluno sem login');
    SET v_aluno = LAST_INSERT_ID();

    INSERT INTO aluno (professor_id, nome)
    VALUES (v_professor, 'Outro aluno sem login');

    INSERT INTO aluno (professor_id, usuario_id, nome)
    VALUES (v_professor, v_login, 'Aluno com login');

    INSERT INTO aula (aluno_id, inicio, fim)
    VALUES (v_aluno, '2027-01-11 17:00:00', '2027-01-11 18:00:00');

    -- Casos que o banco deve recusar.
    -- Cada bloco guarda o código do erro esperado em v_erro.
    BEGIN
        DECLARE CONTINUE HANDLER FOR 1062 SET v_erro = 1062; -- valor repetido
        INSERT INTO usuario (nome, email, senha_hash, perfil)
        VALUES ('Repetido', 'prof@teste.local', 'hash-de-teste', 'ALUNO');
    END;
    IF v_erro <> 1062 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'FALHOU: aceitou e-mail repetido';
    END IF;

    SET v_erro = 0;
    BEGIN
        DECLARE CONTINUE HANDLER FOR 1265 SET v_erro = 1265; -- valor fora do ENUM
        INSERT INTO usuario (nome, email, senha_hash, perfil)
        VALUES ('Diretor', 'diretor@teste.local', 'hash-de-teste', 'DIRETOR');
    END;
    IF v_erro <> 1265 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'FALHOU: aceitou perfil DIRETOR';
    END IF;

    SET v_erro = 0;
    BEGIN
        DECLARE CONTINUE HANDLER FOR 1062 SET v_erro = 1062; -- valor repetido
        INSERT INTO aluno (professor_id, usuario_id, nome)
        VALUES (v_professor, v_login, 'Ficha duplicada');
    END;
    IF v_erro <> 1062 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'FALHOU: aceitou ficha duplicada';
    END IF;

    SET v_erro = 0;
    BEGIN
        DECLARE CONTINUE HANDLER FOR 3819 SET v_erro = 3819; -- regra CHECK violada
        INSERT INTO aula (aluno_id, inicio, fim)
        VALUES (v_aluno, '2027-01-11 18:00:00', '2027-01-11 17:00:00');
    END;
    IF v_erro <> 3819 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'FALHOU: aceitou aula que termina antes de comecar';
    END IF;

    SET v_erro = 0;
    BEGIN
        DECLARE CONTINUE HANDLER FOR 1452 SET v_erro = 1452; -- chave estrangeira inexistente
        INSERT INTO aula (aluno_id, inicio, fim)
        VALUES (-1, '2027-01-11 17:00:00', '2027-01-11 18:00:00');
    END;
    IF v_erro <> 1452 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'FALHOU: aceitou aula de aluno inexistente';
    END IF;

    ROLLBACK;

    -- Só chega aqui se todos os casos passaram.
    SELECT 'OK: cadastros validos aceitos' AS resultado
    UNION ALL SELECT 'OK: e-mail repetido recusado'
    UNION ALL SELECT 'OK: perfil inexistente recusado'
    UNION ALL SELECT 'OK: ficha duplicada recusada'
    UNION ALL SELECT 'OK: aula com fim antes do inicio recusada'
    UNION ALL SELECT 'OK: aula de aluno inexistente recusada';
END $$

DELIMITER ;

CALL testar_regras();

DROP PROCEDURE testar_regras;
