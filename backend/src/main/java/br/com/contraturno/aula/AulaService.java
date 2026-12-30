package br.com.contraturno.aula;

import br.com.contraturno.aluno.Aluno;
import br.com.contraturno.aluno.AlunoService;
import br.com.contraturno.autenticacao.UsuarioLogado;
import br.com.contraturno.erro.Erros;
import br.com.contraturno.usuario.Perfil;
import br.com.contraturno.usuario.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class AulaService {

    private static final Long NENHUMA = 0L;

    private final AulaRepository aulaRepository;
    private final AlunoService alunoService;
    private final UsuarioRepository usuarioRepository;

    public AulaService(AulaRepository aulaRepository, AlunoService alunoService, UsuarioRepository usuarioRepository) {
        this.aulaRepository = aulaRepository;
        this.alunoService = alunoService;
        this.usuarioRepository = usuarioRepository;
    }

    // O professor vê a própria agenda. O aluno vê só as aulas dele.
    @Transactional(readOnly = true)
    public List<AulaResposta> listar(UsuarioLogado usuario, Instant de, Instant ate) {
        validarPeriodo(de, ate);
        if (usuario.perfil() == Perfil.PROFESSOR) {
            return aulaRepository.buscarDoProfessor(usuario.id(), de, ate).stream()
                    .map(AulaResposta::paraProfessor).toList();
        }
        return aulaRepository.buscarDoAluno(usuario.id(), de, ate).stream()
                .map(AulaResposta::paraAluno).toList();
    }

    @Transactional
    public AulaResposta agendar(Long professorId, AulaRequisicao dados) {
        bloquearAgenda(professorId);
        Aluno aluno = buscarAlunoAtivo(professorId, dados.alunoId());
        Instant inicio = semFracao(dados.inicio());
        Instant fim = semFracao(dados.fim());
        validarPeriodo(inicio, fim);
        validarHorarioLivre(professorId, inicio, fim, NENHUMA);

        return AulaResposta.paraProfessor(aulaRepository.save(new Aula(aluno, inicio, fim, dados.observacoes())));
    }

    @Transactional
    public AulaResposta atualizar(Long professorId, Long aulaId, AulaRequisicao dados) {
        bloquearAgenda(professorId);
        Aula aula = buscarDoProfessor(professorId, aulaId);
        // Um aluno desativado continua nas aulas que já tinha, mas não recebe outras.
        Aluno aluno = aula.getAluno().getId().equals(dados.alunoId())
                ? aula.getAluno()
                : buscarAlunoAtivo(professorId, dados.alunoId());
        Instant inicio = semFracao(dados.inicio());
        Instant fim = semFracao(dados.fim());
        validarPeriodo(inicio, fim);
        if (aula.getStatus() != StatusAula.CANCELADA) {
            validarHorarioLivre(professorId, inicio, fim, aulaId);
        }

        aula.atualizar(aluno, inicio, fim, dados.observacoes());
        return AulaResposta.paraProfessor(aula);
    }

    @Transactional
    public AulaResposta alterarStatus(Long professorId, Long aulaId, StatusAula status) {
        bloquearAgenda(professorId);
        Aula aula = buscarDoProfessor(professorId, aulaId);
        // Uma aula cancelada libera o horário. Para voltar, ele precisa continuar livre.
        if (aula.getStatus() == StatusAula.CANCELADA && status != StatusAula.CANCELADA) {
            validarHorarioLivre(professorId, aula.getInicio(), aula.getFim(), aulaId);
        }

        aula.alterarStatus(status);
        return AulaResposta.paraProfessor(aula);
    }

    // Se dois pedidos chegarem juntos, o segundo espera o primeiro terminar.
    // Sem isso, os dois poderiam ver o horário livre e agendar no mesmo lugar.
    private void bloquearAgenda(Long professorId) {
        usuarioRepository.buscarEBloquear(professorId)
                .orElseThrow(() -> Erros.naoEncontrado("Professor não encontrado."));
    }

    private Aula buscarDoProfessor(Long professorId, Long aulaId) {
        return aulaRepository.buscarUma(aulaId, professorId)
                .orElseThrow(() -> Erros.naoEncontrado("Aula não encontrada."));
    }

    private Aluno buscarAlunoAtivo(Long professorId, Long alunoId) {
        Aluno aluno = alunoService.buscarDoProfessor(professorId, alunoId);
        if (!aluno.isAtivo()) {
            throw Erros.conflito("Este aluno está desativado.");
        }
        return aluno;
    }

    private void validarPeriodo(Instant inicio, Instant fim) {
        if (!fim.isAfter(inicio)) {
            throw Erros.invalido("O fim precisa ser depois do início.");
        }
    }

    private void validarHorarioLivre(Long professorId, Instant inicio, Instant fim, Long ignorarId) {
        if (aulaRepository.contarConflitos(professorId, inicio, fim, ignorarId) > 0) {
            throw Erros.conflito("Você já tem uma aula neste horário.");
        }
    }

    // A coluna DATETIME guarda até os segundos.
    private Instant semFracao(Instant data) {
        return data.truncatedTo(ChronoUnit.SECONDS);
    }
}
