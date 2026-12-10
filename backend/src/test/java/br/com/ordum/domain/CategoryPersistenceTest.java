package br.com.ordum.domain;

import br.com.ordum.PostgresTestConfiguration;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "spring.flyway.enabled=true",
                "spring.jpa.hibernate.ddl-auto=validate"
        }
)
@Import(PostgresTestConfiguration.class)
@Transactional
class CategoryPersistenceTest {

    @Autowired
    private EntityManager entityManager;

    @Test
    void devePersistirCategoriaComUuidV7EAuditoria() {
        // Cria uma categoria válida, ainda sem identificador.
        Category category = new Category(
                "Alimentação", TransactionType.EXPENSE
        );
        assertNull(category.getId());

        // Envia a inserção ao PostgreSQL e recupera os valores gerados.
        entityManager.persist(category);
        entityManager.flush();

        assertNotNull(category.getId());
        assertEquals(7, category.getId().version());
        assertNotNull(category.getCreatedAt());
        assertNotNull(category.getUpdatedAt());

        // Limpa a memória da JPA para consultar o registro novamente no banco.
        var id = category.getId();
        entityManager.clear();

        Category saved = entityManager.find(Category.class, id);

        // Confere os dados recuperados do PostgreSQL.
        assertNotNull(saved);
        assertEquals("Alimentação", saved.getName());
        assertEquals(TransactionType.EXPENSE, saved.getType());
        assertEquals(7, saved.getId().version());
        assertNotNull(saved.getCreatedAt());
        assertNotNull(saved.getUpdatedAt());

        // A transação do teste será desfeita automaticamente ao terminar.
    }
}