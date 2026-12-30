package br.com.contraturno.aluno;

public record AlunoResposta(Long id, String nome, String email, String telefone, boolean ativo,
                            boolean temLogin) {

    public static AlunoResposta de(Aluno aluno) {
        return new AlunoResposta(
                aluno.getId(),
                aluno.getNome(),
                aluno.getEmail(),
                aluno.getTelefone(),
                aluno.isAtivo(),
                aluno.getUsuario() != null
        );
    }
}
