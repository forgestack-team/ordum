package br.com.ordum.controller;

import br.com.ordum.PostgresTestConfiguration;
import br.com.ordum.domain.Account;
import br.com.ordum.domain.AccountType;
import br.com.ordum.domain.Category;
import br.com.ordum.domain.TransactionType;
import br.com.ordum.repository.AccountRepository;
import br.com.ordum.repository.CategoryRepository;
import br.com.ordum.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.junit.jupiter.api.AfterEach;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Import(PostgresTestConfiguration.class)
class TransactionControllerTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private Account account;
    private Category expenseCategory;
    private Category incomeCategory;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        transactionRepository.deleteAll();
        accountRepository.deleteAll();
        categoryRepository.deleteAll();

        account = accountRepository.save(new Account(
                "Conta Principal",
                "Banco Exemplo",
                AccountType.CHECKING,
                new BigDecimal("1000.00"),
                true,
                LocalDate.of(2026, 1, 10)
        ));

        expenseCategory = categoryRepository.save(new Category("Moradia", TransactionType.EXPENSE));
        incomeCategory = categoryRepository.save(new Category("Salário", TransactionType.INCOME));
    }

    @Test
    void shouldCreateListFilterUpdateConfirmUndoAndDeleteTransaction() throws Exception {
        String createPayload = """
                {
                  "description": "Aluguel",
                  "amount": 1500.00,
                  "type": "EXPENSE",
                  "accountId": "%s",
                  "categoryId": "%s",
                  "expectedDate": "2026-01-15",
                  "paymentMethod": "PIX",
                  "counterparty": "Imobiliária"
                }
                """.formatted(account.getId(), expenseCategory.getId());

        String responseJson = mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.description").value("Aluguel"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.effectiveDate").value(nullValue()))
                .andExpect(jsonPath("$.paymentMethod").value("PIX"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String id = com.jayway.jsonpath.JsonPath.read(responseJson, "$.id");

        mockMvc.perform(get("/api/v1/transactions")
                        .param("accountId", account.getId().toString())
                        .param("startDate", "2026-01-01")
                        .param("endDate", "2026-01-31")
                        .param("type", "EXPENSE")
                        .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(id));

        String updatePayload = """
                {
                  "description": "Aluguel Atualizado",
                  "amount": 1550.00,
                  "type": "EXPENSE",
                  "accountId": "%s",
                  "categoryId": "%s",
                  "expectedDate": "2026-01-16",
                  "paymentMethod": "CARD",
                  "counterparty": "Imobiliária Central"
                }
                """.formatted(account.getId(), expenseCategory.getId());

        mockMvc.perform(put("/api/v1/transactions/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Aluguel Atualizado"))
                .andExpect(jsonPath("$.paymentMethod").value("CARD"));

        mockMvc.perform(patch("/api/v1/transactions/{id}/confirm", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"effectiveDate\": \"2026-01-16\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.effectiveDate").value("2026-01-16"));

        mockMvc.perform(patch("/api/v1/transactions/{id}/undo-confirmation", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.effectiveDate").value(nullValue()));

        mockMvc.perform(delete("/api/v1/transactions/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void shouldRejectTransactionBeforeAccountReferenceDate() throws Exception {
        String payload = """
                {
                  "description": "Lançamento Antigo",
                  "amount": 100.00,
                  "type": "INCOME",
                  "accountId": "%s",
                  "categoryId": "%s",
                  "expectedDate": "2026-01-05"
                }
                """.formatted(account.getId(), incomeCategory.getId());

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectNonPositiveAmount() throws Exception {
        String payload = """
                {
                  "description": "Valor Zero",
                  "amount": 0,
                  "type": "EXPENSE",
                  "accountId": "%s",
                  "categoryId": "%s",
                  "expectedDate": "2026-01-15"
                }
                """.formatted(account.getId(), expenseCategory.getId());

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest());
    }
    @Test
    void shouldRejectAmountWithMoreThanTwoDecimals() throws Exception {
        String payload = """
                {
                  "description": "Valor inválido",
                  "amount": 0.001,
                  "type": "EXPENSE",
                  "accountId": "%s",
                  "categoryId": "%s",
                  "expectedDate": "2026-01-15"
                }
                """.formatted(account.getId(), expenseCategory.getId());

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest());
    }
    
        // Evita que lançamentos restantes quebrem a limpeza de outros testes (chave estrangeira)
    @AfterEach
    void cleanUp() {
        transactionRepository.deleteAll();
    }

    private String payload(Object accountId, Object categoryId, String expectedDate) {
        return """
                {"description": "Teste", "amount": 10.00, "type": "EXPENSE",
                 "accountId": "%s", "categoryId": "%s", "expectedDate": "%s"}
                """.formatted(accountId, categoryId, expectedDate);
    }

    private String createTransaction() throws Exception {
        String json = mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload(account.getId(), expenseCategory.getId(), "2026-01-15")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(json, "$.id");
    }

    @Test
    void shouldRejectCategoryOfAnotherType() throws Exception {
        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload(account.getId(), incomeCategory.getId(), "2026-01-15")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectAccountChangeThatInvalidatesEffectiveDate() throws Exception {
        String id = createTransaction();
        mockMvc.perform(patch("/api/v1/transactions/{id}/confirm", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"effectiveDate\": \"2026-01-16\"}"))
                .andExpect(status().isOk());

        Account newer = accountRepository.save(new Account("Nova", "Banco",
                br.com.ordum.domain.AccountType.CHECKING, BigDecimal.ZERO, true,
                LocalDate.of(2026, 2, 1)));

        mockMvc.perform(put("/api/v1/transactions/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload(newer.getId(), expenseCategory.getId(), "2026-02-10")))
                .andExpect(status().isBadRequest());
    }

        @Test
    void shouldRejectSecondConfirmation() throws Exception {
        String id = createTransaction();
        mockMvc.perform(patch("/api/v1/transactions/{id}/confirm", id))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/v1/transactions/{id}/confirm", id))
                .andExpect(status().isConflict());
    }

       @Test
    void shouldReturnNotFoundForUnknownIds() throws Exception {
        var unknown = java.util.UUID.randomUUID();
        mockMvc.perform(delete("/api/v1/transactions/{id}", unknown))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/v1/transactions").contentType(MediaType.APPLICATION_JSON)
                        .content(payload(unknown, expenseCategory.getId(), "2026-01-15")))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/v1/transactions").contentType(MediaType.APPLICATION_JSON)
                        .content(payload(account.getId(), unknown, "2026-01-15")))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectDatesBeforeReferenceOnUpdateAndConfirm() throws Exception {
        String id = createTransaction();
        mockMvc.perform(put("/api/v1/transactions/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(payload(account.getId(), expenseCategory.getId(), "2026-01-05")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/v1/transactions/{id}/confirm", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"effectiveDate\": \"2026-01-05\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldFilterByStatus() throws Exception {
        createTransaction();
        mockMvc.perform(get("/api/v1/transactions").param("status", "CONFIRMED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    } 
}
