-- Testa as regras do schema.sql. Pode rodar quantas vezes quiser:
-- o ROLLBACK no final desfaz todos os dados inseridos.
-- Se alguma regra não funcionar, o script para com "FALHOU".

BEGIN;

DO $$
DECLARE
    v_professor BIGINT;
    v_login     BIGINT;
    v_aluno     BIGINT;
BEGIN
    -- Casos que devem funcionar
    INSERT INTO usuario (nome, email, senha_hash, perfil)
    VALUES ('Professora Teste', 'prof@teste.local', 'hash-de-teste', 'PROFESSOR')
    RETURNING id INTO v_professor;

    INSERT INTO usuario (nome, email, senha_hash, perfil)
    VALUES ('Aluno Teste', 'aluno@teste.local', 'hash-de-teste', 'ALUNO')
    RETURNING id INTO v_login;

    INSERT INTO aluno (professor_id, nome)
    VALUES (v_professor, 'Aluno sem login')
    RETURNING id INTO v_aluno;

    INSERT INTO aluno (professor_id, nome)
    VALUES (v_professor, 'Outro aluno sem login');

    INSERT INTO aluno (professor_id, usuario_id, nome)
    VALUES (v_professor, v_login, 'Aluno com login');

    INSERT INTO aula (aluno_id, inicio, fim)
    VALUES (v_aluno, '2027-01-11 14:00-03', '2027-01-11 15:00-03');

    RAISE NOTICE 'OK: cadastros validos aceitos';

    -- Casos que o banco deve recusar
    BEGIN
        INSERT INTO usuario (nome, email, senha_hash, perfil)
        VALUES ('Repetido', 'prof@teste.local', 'hash-de-teste', 'ALUNO');
        RAISE EXCEPTION 'FALHOU: aceitou e-mail repetido';
    EXCEPTION WHEN unique_violation THEN
        RAISE NOTICE 'OK: e-mail repetido recusado';
    END;

    BEGIN
        INSERT INTO usuario (nome, email, senha_hash, perfil)
        VALUES ('Diretor', 'diretor@teste.local', 'hash-de-teste', 'DIRETOR');
        RAISE EXCEPTION 'FALHOU: aceitou perfil DIRETOR';
    EXCEPTION WHEN check_violation THEN
        RAISE NOTICE 'OK: perfil inexistente recusado';
    END;

    BEGIN
        INSERT INTO aluno (professor_id, usuario_id, nome)
        VALUES (v_professor, v_login, 'Ficha duplicada');
        RAISE EXCEPTION 'FALHOU: aceitou ficha duplicada';
    EXCEPTION WHEN unique_violation THEN
        RAISE NOTICE 'OK: ficha duplicada recusada';
    END;

    BEGIN
        INSERT INTO aula (aluno_id, inicio, fim)
        VALUES (v_aluno, '2027-01-11 15:00-03', '2027-01-11 14:00-03');
        RAISE EXCEPTION 'FALHOU: aceitou aula que termina antes de comecar';
    EXCEPTION WHEN check_violation THEN
        RAISE NOTICE 'OK: aula com fim antes do inicio recusada';
    END;

    BEGIN
        INSERT INTO aula (aluno_id, inicio, fim)
        VALUES (-1, '2027-01-11 14:00-03', '2027-01-11 15:00-03');
        RAISE EXCEPTION 'FALHOU: aceitou aula de aluno inexistente';
    EXCEPTION WHEN foreign_key_violation THEN
        RAISE NOTICE 'OK: aula de aluno inexistente recusada';
    END;
END $$;

ROLLBACK;
