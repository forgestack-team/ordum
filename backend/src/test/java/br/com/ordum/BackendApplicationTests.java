package br.com.ordum;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

// Valida a inicialização com PostgreSQL temporário e migrations reais.
@SpringBootTest(
		properties = {
				"spring.flyway.enabled=true",
				"spring.jpa.hibernate.ddl-auto=validate"
		}
)
@Import(PostgresTestConfiguration.class)
class BackendApplicationTests {

	@Test
	void contextLoads() {
		// Passa se o contexto iniciar e o Hibernate validar o esquema.
	}
}