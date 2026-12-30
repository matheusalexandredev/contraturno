package br.com.contraturno.autenticacao;

import br.com.contraturno.usuario.Perfil;
import org.springframework.security.oauth2.jwt.Jwt;

// Quem está fazendo o pedido, segundo o token já conferido pelo Spring Security.
public record UsuarioLogado(Long id, Perfil perfil) {

    public static UsuarioLogado de(Jwt token) {
        return new UsuarioLogado(
                Long.valueOf(token.getSubject()),
                Perfil.valueOf(token.getClaimAsString("perfil"))
        );
    }
}
