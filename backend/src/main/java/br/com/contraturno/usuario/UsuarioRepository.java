package br.com.contraturno.usuario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// O Spring cria a implementação ao iniciar. JpaRepository já traz
// save, findById, findAll e delete.
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // A consulta é deduzida do nome do método: WHERE email = ?
    Optional<Usuario> findByEmail(String email);
}
