package br.com.ordum.domain;

import br.com.ordum.PostgresTestConfiguration;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "spring.flyway.enabled=true",
                "spring.jpa.hibernate.ddl-auto=validate"
        }
)
@Import(PostgresTestConfiguration.class)
class CategoryFlywayTest {

    @Autowired
    private Flyway flyway;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void deveAplicarMigrationDeCategoriasComSucesso() {
        // Confere se os arquivos correspondem ao histórico do banco.
        flyway.validate();

        // Verifica se o Flyway registrou a V3 como aplicada com sucesso.
        Integer migrations = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM flyway_schema_history
                WHERE version = '3'
                  AND script = 'V3__create_categories_table.sql'
                  AND success = TRUE
                """, Integer.class);

        assertEquals(Integer.valueOf(1), migrations);
    }
}