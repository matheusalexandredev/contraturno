package br.com.contraturno.aula;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

// Estas consultas são em JPQL: usam os nomes das classes e dos campos, não os das tabelas.
// O "join fetch" traz o aluno na mesma consulta. Sem ele, seria uma consulta
// a mais por aula, o conhecido problema N+1.
public interface AulaRepository extends JpaRepository<Aula, Long> {

    @Query("""
            select aula from Aula aula join fetch aula.aluno aluno
            where aluno.professor.id = :professorId and aula.inicio < :ate and aula.fim > :de
            order by aula.inicio
            """)
    List<Aula> buscarDoProfessor(@Param("professorId") Long professorId,
                                 @Param("de") Instant de, @Param("ate") Instant ate);

    @Query("""
            select aula from Aula aula join fetch aula.aluno aluno join fetch aluno.professor
            where aluno.usuario.id = :usuarioId and aula.inicio < :ate and aula.fim > :de
            order by aula.inicio
            """)
    List<Aula> buscarDoAluno(@Param("usuarioId") Long usuarioId,
                             @Param("de") Instant de, @Param("ate") Instant ate);

    @Query("""
            select aula from Aula aula join fetch aula.aluno aluno
            where aula.id = :id and aluno.professor.id = :professorId
            """)
    Optional<Aula> buscarUma(@Param("id") Long id, @Param("professorId") Long professorId);

    // Dois horários se cruzam quando cada um começa antes de o outro terminar.
    // Com < e >, uma aula pode começar exatamente quando a anterior acaba.
    @Query("""
            select count(aula) from Aula aula
            where aula.aluno.professor.id = :professorId
              and aula.status <> br.com.contraturno.aula.StatusAula.CANCELADA
              and aula.id <> :ignorarId
              and aula.inicio < :fim and aula.fim > :inicio
            """)
    long contarConflitos(@Param("professorId") Long professorId, @Param("inicio") Instant inicio,
                         @Param("fim") Instant fim, @Param("ignorarId") Long ignorarId);
}
