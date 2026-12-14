package br.com.ordum.domain;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Confere a entidade contra a tabela criada pela V2. Precisa do PostgreSQL disponível.
 */
@SpringBootTest
@Transactional // desfaz os dados ao fim de cada teste
class AccountPersistenceTest {

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void salvaERecuperaConta() {
        var data = LocalDate.of(2026, 12, 1);
        var conta = new Account("Principal", "Nubank", AccountType.SAVINGS, new BigDecimal("100.50"), false, data);

        entityManager.persist(conta);
        entityManager.flush();
        entityManager.clear(); // esvazia o cache para a releitura vir do banco

        var salva = entityManager.find(Account.class, conta.getId());

        assertEquals(7, salva.getId().version());
        assertEquals("Principal", salva.getName());
        assertEquals("Nubank", salva.getInstitution());
        assertEquals(AccountType.SAVINGS, salva.getType());
        assertEquals(new BigDecimal("100.50"), salva.getInitialBalance());
        assertFalse(salva.isVisibleInDashboard());
        assertEquals(data, salva.getReferenceDate());
        assertNotNull(salva.getCreatedAt());
        assertNotNull(salva.getUpdatedAt());
    }
}
