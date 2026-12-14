package br.com.ordum.controller;

import br.com.ordum.PostgresTestConfiguration;
import br.com.ordum.domain.Category;
import br.com.ordum.domain.TransactionType;
import br.com.ordum.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(
        properties = {
                "spring.flyway.enabled=true",
                "spring.jpa.hibernate.ddl-auto=validate"
        }
)
@Import(PostgresTestConfiguration.class)
@Transactional
class CategoryControllerTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private CategoryRepository categoryRepository;

    private MockMvc cliente;

    @BeforeEach
    void prepararCliente() {
        // Usa os controllers e serviços reais configurados pelo Spring.
        cliente = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void deveCadastrarCategoria() throws Exception {
        // Envia um cadastro válido e confere a resposta HTTP.
        cliente.perform(post("/api/v1/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Alimentação",
                                    "type": "EXPENSE"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Alimentação"))
                .andExpect(jsonPath("$.type").value("EXPENSE"));

        // Confere se o cadastro chegou ao PostgreSQL com UUIDv7.
        assertEquals(1L, categoryRepository.count());

        Category saved = categoryRepository.findAll().getFirst();
        assertEquals(7, saved.getId().version());
        assertEquals("Alimentação", saved.getName());
        assertEquals(TransactionType.EXPENSE, saved.getType());
    }

    @Test
    void deveRetornarListaVazia() throws Exception {
        // Sem categorias cadastradas, a resposta deve ser um array vazio.
        cliente.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void deveListarCategoriasPersistidas() throws Exception {
        // Prepara um registro real para conferir o endpoint de listagem.
        Category saved = categoryRepository.saveAndFlush(
                new Category("Salário", TransactionType.INCOME)
        );

        cliente.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(saved.getId().toString()))
                .andExpect(jsonPath("$[0].name").value("Salário"))
                .andExpect(jsonPath("$[0].type").value("INCOME"));
    }

    @Test
    void deveRejeitarDadosInvalidosSemPersistir() throws Exception {
        // Cada exemplo viola uma regra do cadastro.
        String[] requests = {
                """
                {"type": "EXPENSE"}
                """,
                """
                {"name": "", "type": "EXPENSE"}
                """,
                """
                {"name": "   ", "type": "EXPENSE"}
                """,
                """
                {"name": "%s", "type": "EXPENSE"}
                """.formatted("a".repeat(81)),
                """
                {"name": "Alimentação"}
                """,
                """
                {"name": "Alimentação", "type": "INVALID"}
                """
        };

        for (String request : requests) {
            cliente.perform(post("/api/v1/categories")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(request))
                    .andExpect(status().isBadRequest());

            // Uma requisição rejeitada não deve cadastrar uma categoria.
            assertEquals(0L, categoryRepository.count());
        }
    }

    @Test
    void deveAceitarNomeCom80Caracteres() throws Exception {
        // Confere o limite válido também pela entrada HTTP.
        String name = "a".repeat(80);

        cliente.perform(post("/api/v1/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "%s", "type": "INCOME"}
                                """.formatted(name)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value(name))
                .andExpect(jsonPath("$.type").value("INCOME"));

        assertEquals(1L, categoryRepository.count());
    }

    // @Transactional desfaz os cadastros ao terminar cada teste.
}