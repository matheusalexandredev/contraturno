package br.com.contraturno.aula;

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

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/aulas")
public class AulaController {

    private final AulaService aulaService;

    public AulaController(AulaService aulaService) {
        this.aulaService = aulaService;
    }

    // Exemplo: /aulas?de=2027-01-11T03:00:00Z&ate=2027-01-18T03:00:00Z
    @GetMapping
    public List<AulaResposta> listar(@AuthenticationPrincipal Jwt token,
                                     @RequestParam Instant de, @RequestParam Instant ate) {
        return aulaService.listar(UsuarioLogado.de(token), de, ate);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AulaResposta agendar(@AuthenticationPrincipal Jwt token, @Valid @RequestBody AulaRequisicao dados) {
        return aulaService.agendar(UsuarioLogado.de(token).id(), dados);
    }

    @PutMapping("/{id}")
    public AulaResposta atualizar(@AuthenticationPrincipal Jwt token, @PathVariable Long id,
                                  @Valid @RequestBody AulaRequisicao dados) {
        return aulaService.atualizar(UsuarioLogado.de(token).id(), id, dados);
    }

    @PatchMapping("/{id}/status")
    public AulaResposta alterarStatus(@AuthenticationPrincipal Jwt token, @PathVariable Long id,
                                      @Valid @RequestBody StatusRequisicao dados) {
        return aulaService.alterarStatus(UsuarioLogado.de(token).id(), id, dados.status());
    }
}
