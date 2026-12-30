package br.com.contraturno.usuario;

import br.com.contraturno.erro.Erros;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String hashParaComparacao;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.hashParaComparacao = passwordEncoder.encode("senha-que-ninguem-usa");
    }

    @Transactional
    public Usuario criar(String nome, String email, String senha, Perfil perfil) {
        String emailNormalizado = normalizar(email);
        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            throw Erros.conflito("Já existe um login com este e-mail.");
        }
        return usuarioRepository.save(new Usuario(nome.strip(), emailNormalizado, gerarHash(senha), perfil));
    }

    // A mensagem é a mesma para e-mail inexistente e senha errada,
    // para não revelar quais e-mails têm cadastro.
    @Transactional(readOnly = true)
    public Usuario autenticar(String email, String senha) {
        Usuario usuario = usuarioRepository.findByEmail(normalizar(email)).orElse(null);

        // Compara mesmo sem usuário, para as duas situações levarem o mesmo tempo.
        String hash = usuario == null ? hashParaComparacao : usuario.getSenhaHash();
        boolean senhaCorreta = passwordEncoder.matches(senha, hash);

        if (usuario == null || !senhaCorreta) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha incorretos.");
        }
        return usuario;
    }

    @Transactional(readOnly = true)
    public Usuario buscar(Long id) {
        return usuarioRepository.findById(id).orElseThrow(() -> Erros.naoEncontrado("Usuário não encontrado."));
    }

    // Não há save(): dentro da transação, o Hibernate percebe a mudança e faz o UPDATE.
    @Transactional
    public void trocarSenha(Long id, String senhaAtual, String novaSenha) {
        Usuario usuario = buscar(id);
        if (!passwordEncoder.matches(senhaAtual, usuario.getSenhaHash())) {
            throw Erros.invalido("A senha atual está incorreta.");
        }
        usuario.alterarSenha(gerarHash(novaSenha));
    }

    // O BCrypt aceita até 72 bytes, e letras com acento ocupam mais de um.
    private String gerarHash(String senha) {
        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw Erros.invalido("A senha é longa demais.");
        }
        return passwordEncoder.encode(senha);
    }

    private String normalizar(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
