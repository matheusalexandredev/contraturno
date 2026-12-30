package br.com.contraturno.aula;

import java.time.Instant;

public record AulaResposta(Long id, Long alunoId, String alunoNome, String professorNome,
                           Instant inicio, Instant fim, StatusAula status, String observacoes) {

    public static AulaResposta paraProfessor(Aula aula) {
        return new AulaResposta(aula.getId(), aula.getAluno().getId(), aula.getAluno().getNome(), null,
                aula.getInicio(), aula.getFim(), aula.getStatus(), aula.getObservacoes());
    }

    // As observações são anotações do professor, então o aluno não as recebe.
    public static AulaResposta paraAluno(Aula aula) {
        return new AulaResposta(aula.getId(), aula.getAluno().getId(), aula.getAluno().getNome(),
                aula.getAluno().getProfessor().getNome(),
                aula.getInicio(), aula.getFim(), aula.getStatus(), null);
    }
}
