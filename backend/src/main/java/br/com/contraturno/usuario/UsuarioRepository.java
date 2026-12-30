package br.com.contraturno.usuario;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

// O Spring cria a implementação ao iniciar. JpaRepository já traz
// save, findById, findAll e delete.
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // A consulta é deduzida do nome do método: WHERE email = ?
    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    // SELECT ... FOR UPDATE: quem pedir a mesma linha espera a transação atual terminar.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Usuario u where u.id = :id")
    Optional<Usuario> buscarEBloquear(@Param("id") Long id);
}
