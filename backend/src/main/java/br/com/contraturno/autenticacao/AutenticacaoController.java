package br.com.contraturno.autenticacao;

import br.com.contraturno.usuario.Perfil;
import br.com.contraturno.usuario.Usuario;
import br.com.contraturno.usuario.UsuarioResposta;
import br.com.contraturno.usuario.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AutenticacaoController {

    private final UsuarioService usuarioService;
    private final TokenService tokenService;

    public AutenticacaoController(UsuarioService usuarioService, TokenService tokenService) {
        this.usuarioService = usuarioService;
        this.tokenService = tokenService;
    }

    // O cadastro aberto cria sempre um professor. O login do aluno é criado pelo professor dele.
    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public LoginResposta cadastrar(@Valid @RequestBody CadastroRequisicao dados) {
        Usuario usuario = usuarioService.criar(dados.nome(), dados.email(), dados.senha(), Perfil.PROFESSOR);
        return responder(usuario);
    }

    @PostMapping("/login")
    public LoginResposta entrar(@Valid @RequestBody LoginRequisicao dados) {
        return responder(usuarioService.autenticar(dados.email(), dados.senha()));
    }

    @GetMapping("/eu")
    public UsuarioResposta eu(@AuthenticationPrincipal Jwt token) {
        return UsuarioResposta.de(usuarioService.buscar(UsuarioLogado.de(token).id()));
    }

    @PutMapping("/senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void trocarSenha(@AuthenticationPrincipal Jwt token, @Valid @RequestBody TrocaDeSenhaRequisicao dados) {
        usuarioService.trocarSenha(UsuarioLogado.de(token).id(), dados.senhaAtual(), dados.novaSenha());
    }

    private LoginResposta responder(Usuario usuario) {
        return new LoginResposta(tokenService.gerar(usuario), UsuarioResposta.de(usuario));
    }
}
