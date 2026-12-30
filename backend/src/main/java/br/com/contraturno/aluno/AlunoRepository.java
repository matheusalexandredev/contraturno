package br.com.contraturno.aluno;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    // WHERE professor_id = ? ORDER BY nome
    // Cada professor vê somente os próprios alunos.
    List<Aluno> findByProfessorIdOrderByNome(Long professorId);
}
