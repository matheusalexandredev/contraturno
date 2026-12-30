package br.com.contraturno.usuario;

// Não tem senhaHash: ele nunca sai da API.
public record UsuarioResposta(Long id, String nome, String email, Perfil perfil) {

    public static UsuarioResposta de(Usuario usuario) {
        return new UsuarioResposta(usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getPerfil());
    }
}
