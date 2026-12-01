package br.com.ordum.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CategoryTest {

    @Test
    void deveCriarCategoriaValida() {
        // Cria uma categoria de despesa com dados válidos.
        Category category = new Category(
                "Alimentação", TransactionType.EXPENSE);

        // Confere se os dados recebidos foram preservados.
        assertEquals("Alimentação", category.getName());
        assertEquals(TransactionType.EXPENSE, category.getType());
    }

    @Test
    void deveRejeitarNomeAusenteOuEmBranco() {
        // Nome nulo, vazio ou só com espaços deve ser rejeitado.
        assertThrows(IllegalArgumentException.class,
                () -> new Category(null, TransactionType.EXPENSE));

        assertThrows(IllegalArgumentException.class,
                () -> new Category("", TransactionType.EXPENSE));

        assertThrows(IllegalArgumentException.class,
                () -> new Category("   ", TransactionType.EXPENSE));
    }

    @Test
    void deveAceitarNomeCom80Caracteres() {
        // Verifica o maior tamanho permitido para o nome.
        Category category = new Category(
                "a".repeat(80), TransactionType.INCOME);

        assertEquals(80, category.getName().length());
    }

    @Test
    void deveRejeitarNomeComMaisDe80Caracteres() {
        // Um caractere acima do limite já deve impedir a criação.
        assertThrows(IllegalArgumentException.class,
                () -> new Category(
                        "a".repeat(81), TransactionType.INCOME));
    }

    @Test
    void deveRejeitarTipoAusente() {
        // Toda categoria precisa indicar receita ou despesa.
        assertThrows(IllegalArgumentException.class,
                () -> new Category("Salário", null));
    }
}