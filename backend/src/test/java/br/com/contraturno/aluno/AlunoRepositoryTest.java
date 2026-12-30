package br.com.contraturno.aluno;

import br.com.contraturno.usuario.Perfil;
import br.com.contraturno.usuario.Usuario;
import br.com.contraturno.usuario.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class AlunoRepositoryTest {

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void listaSomenteOsAlunosDoProfessorEmOrdemDeNome() {
        Usuario ana = usuarioRepository.save(
                new Usuario("Ana", "ana@teste.local", "hash-de-teste", Perfil.PROFESSOR));
        Usuario bruno = usuarioRepository.save(
                new Usuario("Bruno", "bruno@teste.local", "hash-de-teste", Perfil.PROFESSOR));

        alunoRepository.save(new Aluno(ana, "Pedro", null, null));
        alunoRepository.save(new Aluno(ana, "Carla", "carla@teste.local", "11999990000"));
        alunoRepository.save(new Aluno(bruno, "Lucas", null, null));

        // Envia os INSERTs e esvazia a memória, para a busca vir mesmo do banco.
        entityManager.flush();
        entityManager.clear();

        List<Aluno> alunos = alunoRepository.findByProfessorIdOrderByNome(ana.getId());

        assertEquals(List.of("Carla", "Pedro"), alunos.stream().map(Aluno::getNome).toList());

        Aluno carla = alunos.get(0);
        assertEquals("Ana", carla.getProfessor().getNome());
        assertEquals("carla@teste.local", carla.getEmail());
        assertEquals("11999990000", carla.getTelefone());
        assertTrue(carla.isAtivo());
        assertNull(carla.getUsuario());
    }
}
