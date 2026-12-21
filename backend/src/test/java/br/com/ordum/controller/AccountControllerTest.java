package br.com.ordum.controller;

import br.com.ordum.PostgresTestConfiguration;
import br.com.ordum.domain.Account;
import br.com.ordum.domain.AccountType;
import br.com.ordum.repository.AccountRepository;
import jakarta.persistence.EntityManager;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
public class AccountControllerTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private EntityManager entityManager;

    private MockMvc mockMvc;

    @BeforeEach
    void prepararMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void deveCadastrarConta() throws Exception {
        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {
                                    "name": "Nubank",
                                    "institution": "Nubank",
                                    "type": "CHECKING",
                                    "initialBalance": 200.00,
                                    "visibleInDashboard": true,
                                    "referenceDate": "2026-12-12"
                                }
                                """)).andExpect(status().isCreated())
                .andExpect((jsonPath("$.id").isNotEmpty()))
                .andExpect(jsonPath("$.name").value("Nubank"))
                .andExpect(jsonPath("$.institution").value("Nubank"))
                .andExpect(jsonPath("$.type").value("CHECKING"))
                .andExpect(jsonPath("$.initialBalance").value(200.00))
                .andExpect(jsonPath("$.visibleInDashboard").value(true))
                .andExpect(jsonPath("$.referenceDate").value("2026-12-12"));

        assertEquals(1L, accountRepository.count());

        Account saved = accountRepository.findAll().getFirst();
        assertEquals(7, saved.getId().version());
        assertEquals("Nubank", saved.getName());
        assertEquals(AccountType.CHECKING, saved.getType());
    }

    @Test
    void deveListarContasPersistidas() throws Exception {
        Account saved = accountRepository.saveAndFlush(criarConta());

        mockMvc.perform(get("/api/v1/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(saved.getId().toString()))
                .andExpect(jsonPath("$[0].name").value("Nubank"))
                .andExpect(jsonPath("$[0].institution").value("Nubank"))
                .andExpect(jsonPath("$[0].type").value("CHECKING"))
                .andExpect(jsonPath("$[0].initialBalance").value(200.00))
                .andExpect(jsonPath("$[0].visibleInDashboard").value(true))
                .andExpect(jsonPath("$[0].referenceDate").value("2026-12-12"));

    }

    @Test
    void deveAlterarContaComSucesso() throws Exception {
        Account saved = accountRepository.saveAndFlush(criarConta());

        mockMvc.perform(put("/api/v1/accounts/" + saved.getId()).contentType(MediaType.APPLICATION_JSON).content("""
                                {
                                    "name": "Reserva - Nubank",
                                    "institution": "Nubank",
                                    "type": "SAVINGS",
                                    "initialBalance": 200.00,
                                    "visibleInDashboard": false,
                                    "referenceDate": "2026-12-12"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId().toString()))
                .andExpect(jsonPath("$.name").value("Reserva - Nubank"))
                .andExpect(jsonPath("$.type").value("SAVINGS"))
                .andExpect(jsonPath("$.initialBalance").value(200.00))
                .andExpect(jsonPath("$.visibleInDashboard").value(false))
                .andExpect(jsonPath("$.referenceDate").value("2026-12-12"));

        entityManager.flush();
        entityManager.clear();

        Account update = accountRepository.findById(saved.getId()).orElseThrow();

        assertEquals("Reserva - Nubank", update.getName());
        assertEquals(AccountType.SAVINGS, update.getType());
        assertEquals(0, new BigDecimal("200.00").compareTo(update.getInitialBalance()));

    }

    @Test
    void deveRetornarErro404AoAlterarContaInexistente() throws Exception {
        mockMvc.perform(put("/api/v1/accounts/" + UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content("""
                                {
                                    "name": "Reserva - Nubank",
                                    "institution": "Nubank",
                                    "type": "SAVINGS",
                                    "initialBalance": 200.00,
                                    "visibleInDashboard": false,
                                    "referenceDate": "2026-12-12"
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRejeitarAlterarSaldoInicial() throws Exception {
        Account saved = accountRepository.saveAndFlush(criarConta());

        mockMvc.perform(put("/api/v1/accounts/" + saved.getId()).contentType(MediaType.APPLICATION_JSON).content("""
                                {
                                    "name": "Reserva - Nubank",
                                    "institution": "Nubank",
                                    "type": "SAVINGS",
                                    "initialBalance": 400.00,
                                    "visibleInDashboard": false,
                                    "referenceDate": "2026-12-12"
                                }
                                """)).andExpect(status().isBadRequest());

        entityManager.flush();
        entityManager.clear();

        Account fromDb = accountRepository.findById(saved.getId()).orElseThrow();
        assertEquals("Nubank", fromDb.getName());
        assertEquals(0, new BigDecimal("200.00").compareTo(fromDb.getInitialBalance()));
    }

    @Test
    void deveRejeitarAlterarDataReferencia() throws Exception {
        Account saved = accountRepository.saveAndFlush(criarConta());

        mockMvc.perform(put("/api/v1/accounts/" + saved.getId()).contentType(MediaType.APPLICATION_JSON).content("""
                                {
                                    "name": "Reserva - Nubank",
                                    "institution": "Nubank",
                                    "type": "SAVINGS",
                                    "initialBalance": 200.00,
                                    "visibleInDashboard": false,
                                    "referenceDate": "2026-12-13"
                                }
                                """)).andExpect(status().isBadRequest());

        entityManager.flush();
        entityManager.clear();

        Account fromDb = accountRepository.findById(saved.getId()).orElseThrow();
        assertEquals("Nubank", fromDb.getName());
        assertEquals(LocalDate.of(2026, 12, 12), fromDb.getReferenceDate());
    }

    @Test
    void deveRejeitarDadosInvalidosSemPersistir() throws Exception {
        // Cada exemplo viola uma regra do cadastro.
        String[] requests = {
                """
                {"institution": "Nubank", "type": "CHECKING", "referenceDate": "2026-12-12"}
                """,
                """
                {"name": "", "institution": "Nubank", "type": "CHECKING", "referenceDate": "2026-12-12"}
                """,
                """
                {"name": "   ", "institution": "Nubank", "type": "CHECKING", "referenceDate": "2026-12-12"}
                """,
                """
                {"name": "%s", "institution": "Nubank", "type": "CHECKING", "referenceDate": "2026-12-12"}
                """.formatted("a".repeat(101)),
                """
                {"name": "Nubank", "type": "CHECKING", "referenceDate": "2026-12-12"}
                """,
                """
                {"name": "Nubank", "institution": "", "type": "CHECKING", "referenceDate": "2026-12-12"}
                """,
                """
                {"name": "Nubank", "institution": "Nubank", "referenceDate": "2026-12-12"}
                """,
                """
                {"name": "Nubank", "institution": "Nubank", "type": "INVESTIMENTO", "referenceDate": "2026-12-12"}
                """,
                """
                {"name": "Nubank", "institution": "Nubank", "type": "CHECKING"}
                """,
                """
                {"name": "Nubank", "institution": "Nubank", "type": "CHECKING", "initialBalance": 10.001, "referenceDate": "2026-12-12"}
                """
        };

        for (String request : requests) {
            mockMvc.perform(post("/api/v1/accounts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(request))
                    .andExpect(status().isBadRequest());

            // Uma requisição rejeitada não deve cadastrar uma conta.
            assertEquals(0L, accountRepository.count());
        }
    }

    private Account criarConta() {
        return new Account("Nubank", "Nubank", AccountType.CHECKING, new BigDecimal("200.00"), true, LocalDate.of(2026, 12, 12));
    }
}
