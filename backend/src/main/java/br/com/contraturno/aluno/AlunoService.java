package br.com.contraturno.aluno;

import br.com.contraturno.erro.Erros;
import br.com.contraturno.usuario.Perfil;
import br.com.contraturno.usuario.Usuario;
import br.com.contraturno.usuario.UsuarioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Regras do cadastro de alunos. Todo método recebe o professor logado
// e só enxerga os alunos dele.
@Service
public class AlunoService {

    private final AlunoRepository alunoRepository;
    private final UsuarioService usuarioService;

    public AlunoService(AlunoRepository alunoRepository, UsuarioService usuarioService) {
        this.alunoRepository = alunoRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional(readOnly = true)
    public List<AlunoResposta> listar(Long professorId, boolean somenteAtivos) {
        List<Aluno> alunos = somenteAtivos
                ? alunoRepository.findByProfessorIdAndAtivoTrueOrderByNome(professorId)
                : alunoRepository.findByProfessorIdOrderByNome(professorId);
        return alunos.stream().map(AlunoResposta::de).toList();
    }

    @Transactional(readOnly = true)
    public AlunoResposta buscar(Long professorId, Long alunoId) {
        return AlunoResposta.de(buscarDoProfessor(professorId, alunoId));
    }

    @Transactional
    public AlunoResposta cadastrar(Long professorId, AlunoRequisicao dados) {
        Usuario professor = usuarioService.buscar(professorId);
        Aluno aluno = new Aluno(professor, dados.nome().strip(), limpar(dados.email()), limpar(dados.telefone()));
        return AlunoResposta.de(alunoRepository.save(aluno));
    }

    @Transactional
    public AlunoResposta atualizar(Long professorId, Long alunoId, AlunoRequisicao dados) {
        Aluno aluno = buscarDoProfessor(professorId, alunoId);
        aluno.atualizar(dados.nome().strip(), limpar(dados.email()), limpar(dados.telefone()));
        return AlunoResposta.de(aluno);
    }

    // Em vez de apagar, desativa. Assim o histórico de aulas continua existindo.
    @Transactional
    public AlunoResposta alterarAtivo(Long professorId, Long alunoId, boolean ativo) {
        Aluno aluno = buscarDoProfessor(professorId, alunoId);
        aluno.alterarAtivo(ativo);
        return AlunoResposta.de(aluno);
    }

    // Se algo falhar no meio, a transação desfaz tudo: não sobra login sem aluno.
    @Transactional
    public AlunoResposta criarLogin(Long professorId, Long alunoId, LoginDoAlunoRequisicao dados) {
        Aluno aluno = buscarDoProfessor(professorId, alunoId);
        if (aluno.getUsuario() != null) {
            throw Erros.conflito("Este aluno já tem login.");
        }
        aluno.vincularLogin(usuarioService.criar(aluno.getNome(), dados.email(), dados.senha(), Perfil.ALUNO));
        return AlunoResposta.de(aluno);
    }

    // Aluno de outro professor responde "não encontrado", para não revelar que ele existe.
    public Aluno buscarDoProfessor(Long professorId, Long alunoId) {
        return alunoRepository.findByIdAndProfessorId(alunoId, professorId)
                .orElseThrow(() -> Erros.naoEncontrado("Aluno não encontrado."));
    }

    // Campo opcional em branco vira null, para o banco não guardar texto vazio.
    private String limpar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.strip();
    }
}
