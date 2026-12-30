package br.com.contraturno;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Testa a API inteira, do pedido HTTP até o MySQL. O @Transactional desfaz os dados ao final.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiTest {

    private static final String SEMANA = "/aulas?de=2030-01-07T00:00:00Z&ate=2030-01-14T00:00:00Z";

    @Autowired
    private MockMvc mockMvc;

    private String ana;
    private String bruno;

    @BeforeEach
    void cadastrarProfessores() throws Exception {
        ana = cadastrar("Ana", "ana@teste.local");
        bruno = cadastrar("Bruno", "bruno@teste.local");
    }

    // ---------- Login ----------

    @Test
    void loginFuncionaSemDiferenciarMaiusculas() throws Exception {
        String token = entrar(" ANA@teste.local ", "senha-segura");
        pedir(HttpMethod.GET, "/auth/eu", token, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Ana"))
                .andExpect(jsonPath("$.perfil").value("PROFESSOR"))
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    @Test
    void recusaSenhaErradaEEmailInexistenteComAMesmaMensagem() throws Exception {
        for (String email : new String[]{"ana@teste.local", "ninguem@teste.local"}) {
            pedir(HttpMethod.POST, "/auth/login", null, "{\"email\":\"%s\",\"senha\":\"errada\"}".formatted(email))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.detail").value("E-mail ou senha incorretos."));
        }
    }

    @Test
    void recusaCadastroRepetidoOuInvalido() throws Exception {
        pedir(HttpMethod.POST, "/auth/cadastro", null,
                "{\"nome\":\"Outra\",\"email\":\"Ana@teste.local\",\"senha\":\"senha-segura\"}")
                .andExpect(status().isConflict());
        pedir(HttpMethod.POST, "/auth/cadastro", null, "{\"nome\":\"\",\"email\":\"x\",\"senha\":\"123\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.email").exists())
                .andExpect(jsonPath("$.campos.senha").exists());
    }

    @Test
    void exigeTokenValido() throws Exception {
        pedir(HttpMethod.GET, "/alunos", null, null).andExpect(status().isUnauthorized());

        // Troca o conteúdo do token e mantém a assinatura antiga.
        String[] partes = ana.split("\\.");
        String adulterado = partes[0] + "." + bruno.split("\\.")[1] + "." + partes[2];
        pedir(HttpMethod.GET, "/alunos", adulterado, null).andExpect(status().isUnauthorized());
    }

    @Test
    void trocaASenha() throws Exception {
        pedir(HttpMethod.PUT, "/auth/senha", ana, "{\"senhaAtual\":\"errada\",\"novaSenha\":\"outra-senha\"}")
                .andExpect(status().isBadRequest());
        pedir(HttpMethod.PUT, "/auth/senha", ana, "{\"senhaAtual\":\"senha-segura\",\"novaSenha\":\"outra-senha\"}")
                .andExpect(status().isNoContent());
        entrar("ana@teste.local", "outra-senha");
    }

    // ---------- Alunos ----------

    @Test
    void cadastraEditaEDesativaAluno() throws Exception {
        long id = criarAluno(ana, "Carla");
        pedir(HttpMethod.PUT, "/alunos/" + id, ana, "{\"nome\":\"Carla Dias\",\"email\":\"\",\"telefone\":\"11999990000\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Carla Dias"))
                .andExpect(jsonPath("$.email").isEmpty());
        pedir(HttpMethod.PATCH, "/alunos/" + id + "/ativo", ana, "{\"ativo\":false}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));

        pedir(HttpMethod.GET, "/alunos", ana, null).andExpect(jsonPath("$.length()").value(1));
        pedir(HttpMethod.GET, "/alunos?somenteAtivos=true", ana, null).andExpect(jsonPath("$.length()").value(0));

        pedir(HttpMethod.POST, "/aulas", ana, aula(id, "14:00", "15:00")).andExpect(status().isConflict());
    }

    @Test
    void professorNaoAcessaAlunosNemAulasDeOutro() throws Exception {
        long aluno = criarAluno(ana, "Carla");
        long aula = agendar(ana, aluno, "14:00", "15:00");

        pedir(HttpMethod.GET, "/alunos", bruno, null).andExpect(jsonPath("$.length()").value(0));
        pedir(HttpMethod.GET, "/alunos/" + aluno, bruno, null).andExpect(status().isNotFound());
        pedir(HttpMethod.PUT, "/alunos/" + aluno, bruno, "{\"nome\":\"X\"}").andExpect(status().isNotFound());
        pedir(HttpMethod.POST, "/alunos/" + aluno + "/login", bruno,
                "{\"email\":\"x@teste.local\",\"senha\":\"senha-segura\"}").andExpect(status().isNotFound());
        pedir(HttpMethod.POST, "/aulas", bruno, aula(aluno, "16:00", "17:00")).andExpect(status().isNotFound());
        pedir(HttpMethod.PATCH, "/aulas/" + aula + "/status", bruno, "{\"status\":\"CANCELADA\"}")
                .andExpect(status().isNotFound());
        pedir(HttpMethod.GET, SEMANA, bruno, null).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void alunoEntraEVeSomenteAsPropriasAulas() throws Exception {
        long carla = criarAluno(ana, "Carla");
        long pedro = criarAluno(ana, "Pedro");
        agendar(ana, carla, "14:00", "15:00");
        agendar(ana, pedro, "15:00", "16:00");

        String login = "{\"email\":\"carla@teste.local\",\"senha\":\"senha-inicial\"}";
        pedir(HttpMethod.POST, "/alunos/" + carla + "/login", ana, login)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.temLogin").value(true));
        pedir(HttpMethod.POST, "/alunos/" + carla + "/login", ana, login).andExpect(status().isConflict());

        String tokenDaCarla = entrar("carla@teste.local", "senha-inicial");
        pedir(HttpMethod.GET, SEMANA, tokenDaCarla, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].alunoNome").value("Carla"))
                .andExpect(jsonPath("$[0].professorNome").value("Ana"))
                .andExpect(jsonPath("$[0].observacoes").isEmpty());
        pedir(HttpMethod.GET, "/alunos", tokenDaCarla, null).andExpect(status().isForbidden());
        pedir(HttpMethod.POST, "/aulas", tokenDaCarla, aula(carla, "17:00", "18:00")).andExpect(status().isForbidden());
    }

    // ---------- Agenda ----------

    @Test
    void recusaHorariosQueSeCruzam() throws Exception {
        long aluno = criarAluno(ana, "Carla");
        long primeira = agendar(ana, aluno, "14:00", "15:00");

        pedir(HttpMethod.POST, "/aulas", ana, aula(aluno, "14:30", "15:30")).andExpect(status().isConflict());
        pedir(HttpMethod.POST, "/aulas", ana, aula(aluno, "13:00", "16:00")).andExpect(status().isConflict());
        pedir(HttpMethod.POST, "/aulas", ana, aula(aluno, "15:00", "14:00")).andExpect(status().isBadRequest());

        // Uma logo depois da outra pode, e outro professor tem a própria agenda.
        agendar(ana, aluno, "15:00", "16:00");
        agendar(bruno, criarAluno(bruno, "Lucas"), "14:00", "15:00");

        // Mudar a aula para um horário que cruza com o dela mesma pode.
        pedir(HttpMethod.PUT, "/aulas/" + primeira, ana, aula(aluno, "13:30", "14:30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inicio").value("2030-01-10T13:30:00Z"));
    }

    @Test
    void aulaCanceladaLiberaOHorario() throws Exception {
        long aluno = criarAluno(ana, "Carla");
        long cancelada = agendar(ana, aluno, "14:00", "15:00");
        pedir(HttpMethod.PATCH, "/aulas/" + cancelada + "/status", ana, "{\"status\":\"CANCELADA\"}")
                .andExpect(status().isOk());

        agendar(ana, aluno, "14:00", "15:00");

        pedir(HttpMethod.PATCH, "/aulas/" + cancelada + "/status", ana, "{\"status\":\"AGENDADA\"}")
                .andExpect(status().isConflict());
    }

    @Test
    void dadosMalFormadosRespondem400() throws Exception {
        pedir(HttpMethod.POST, "/aulas", ana, "{\"alunoId\":1,\"inicio\":\"ontem\"}").andExpect(status().isBadRequest());
        pedir(HttpMethod.GET, "/aulas", ana, null).andExpect(status().isBadRequest());
        pedir(HttpMethod.GET, "/alunos/abc", ana, null).andExpect(status().isBadRequest());
    }

    // ---------- Apoio ----------

    private String cadastrar(String nome, String email) throws Exception {
        String corpo = "{\"nome\":\"%s\",\"email\":\"%s\",\"senha\":\"senha-segura\"}".formatted(nome, email);
        return ler(pedir(HttpMethod.POST, "/auth/cadastro", null, corpo).andExpect(status().isCreated()), "$.token");
    }

    private String entrar(String email, String senha) throws Exception {
        String corpo = "{\"email\":\"%s\",\"senha\":\"%s\"}".formatted(email, senha);
        return ler(pedir(HttpMethod.POST, "/auth/login", null, corpo).andExpect(status().isOk()), "$.token");
    }

    private long criarAluno(String token, String nome) throws Exception {
        Number id = ler(pedir(HttpMethod.POST, "/alunos", token, "{\"nome\":\"%s\"}".formatted(nome))
                .andExpect(status().isCreated()), "$.id");
        return id.longValue();
    }

    private long agendar(String token, long alunoId, String inicio, String fim) throws Exception {
        Number id = ler(pedir(HttpMethod.POST, "/aulas", token, aula(alunoId, inicio, fim))
                .andExpect(status().isCreated()), "$.id");
        return id.longValue();
    }

    private String aula(long alunoId, String inicio, String fim) {
        return """
                {"alunoId":%d,"inicio":"2030-01-10T%s:00Z","fim":"2030-01-10T%s:00Z","observacoes":"Revisar frações"}
                """.formatted(alunoId, inicio, fim);
    }

    private ResultActions pedir(HttpMethod metodo, String endereco, String token, String corpo) throws Exception {
        MockHttpServletRequestBuilder pedido = request(metodo, endereco);
        if (token != null) {
            pedido.header("Authorization", "Bearer " + token);
        }
        if (corpo != null) {
            pedido.contentType(MediaType.APPLICATION_JSON).content(corpo);
        }
        return mockMvc.perform(pedido);
    }

    private <T> T ler(ResultActions resposta, String caminho) throws Exception {
        return JsonPath.read(resposta.andReturn().getResponse().getContentAsString(), caminho);
    }
}
