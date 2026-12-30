package br.com.contraturno.usuario;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

// Sobe só a parte de banco e desfaz os dados ao final de cada teste.
@DataJpaTest
// NONE: usa o MySQL configurado, em vez de trocar por um banco em memória.
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UsuarioRepositoryTest {

    @Autowired
    private UsuarioRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void salvaEBuscaUsuarioPorEmail() {
        repository.save(new Usuario("Ana", "ana@teste.local", "hash-de-teste", Perfil.PROFESSOR));

        // Envia o INSERT e esvazia a memória, para a busca vir mesmo do banco.
        entityManager.flush();
        entityManager.clear();

        Usuario encontrado = repository.findByEmail("ana@teste.local").orElseThrow();

        assertNotNull(encontrado.getId());
        assertEquals("Ana", encontrado.getNome());
        assertEquals(Perfil.PROFESSOR, encontrado.getPerfil());
        assertNotNull(encontrado.getCriadoEm());
    }
}
