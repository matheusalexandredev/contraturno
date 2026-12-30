package br.com.contraturno.aluno;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    // Todos os alunos do professor, em ordem de nome.
    List<Aluno> findByProfessorIdOrderByNome(Long professorId);

    // Busca somente alunos ativos do professor, em ordem alfabética.
    List<Aluno> findByProfessorIdAndAtivoTrueOrderByNome(Long professorId);

    // Busca pelo id E pelo professor: o aluno de outro professor não é encontrado.
    Optional<Aluno> findByIdAndProfessorId(Long id, Long professorId);
}
