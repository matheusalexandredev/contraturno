package br.com.contraturno.aluno;

import br.com.contraturno.autenticacao.UsuarioLogado;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// O professor vem sempre do token, nunca do endereço. Assim ninguém
// consegue ver alunos de outro professor trocando um número.
@RestController
@RequestMapping("/alunos")
public class AlunoController {

    private final AlunoService alunoService;

    public AlunoController(AlunoService alunoService) {
        this.alunoService = alunoService;
    }

    @GetMapping
    public List<AlunoResposta> listar(@AuthenticationPrincipal Jwt token,
                                      @RequestParam(defaultValue = "false") boolean somenteAtivos) {
        return alunoService.listar(UsuarioLogado.de(token).id(), somenteAtivos);
    }

    @GetMapping("/{id}")
    public AlunoResposta buscar(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        return alunoService.buscar(UsuarioLogado.de(token).id(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AlunoResposta cadastrar(@AuthenticationPrincipal Jwt token, @Valid @RequestBody AlunoRequisicao dados) {
        return alunoService.cadastrar(UsuarioLogado.de(token).id(), dados);
    }

    @PutMapping("/{id}")
    public AlunoResposta atualizar(@AuthenticationPrincipal Jwt token, @PathVariable Long id,
                                   @Valid @RequestBody AlunoRequisicao dados) {
        return alunoService.atualizar(UsuarioLogado.de(token).id(), id, dados);
    }

    @PatchMapping("/{id}/ativo")
    public AlunoResposta alterarAtivo(@AuthenticationPrincipal Jwt token, @PathVariable Long id,
                                      @Valid @RequestBody AtivoRequisicao dados) {
        return alunoService.alterarAtivo(UsuarioLogado.de(token).id(), id, dados.ativo());
    }

    @PostMapping("/{id}/login")
    @ResponseStatus(HttpStatus.CREATED)
    public AlunoResposta criarLogin(@AuthenticationPrincipal Jwt token, @PathVariable Long id,
                                    @Valid @RequestBody LoginDoAlunoRequisicao dados) {
        return alunoService.criarLogin(UsuarioLogado.de(token).id(), id, dados);
    }
}
