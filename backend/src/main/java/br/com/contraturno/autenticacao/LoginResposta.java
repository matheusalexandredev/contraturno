package br.com.contraturno.autenticacao;

import br.com.contraturno.usuario.UsuarioResposta;

public record LoginResposta(String token, UsuarioResposta usuario) {
}
