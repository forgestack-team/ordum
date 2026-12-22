package br.com.ordum.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionTest {

    @Test
    void shouldStartPendingAndAllowConfirmAndUndo() {
        Account account = new Account("Conta Corrente", "Banco", AccountType.CHECKING, BigDecimal.ZERO, true, LocalDate.of(2026, 1, 1));
        Category category = new Category("Alimentação", TransactionType.EXPENSE);

        Transaction transaction = new Transaction(
                "Mercado",
                new BigDecimal("150.00"),
                TransactionType.EXPENSE,
                LocalDate.of(2026, 1, 10),
                PaymentMethod.PIX,
                "Supermercado",
                account,
                category
        );

        assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.PENDING);
        assertThat(transaction.getEffectiveDate()).isNull();

        LocalDate effectiveDate = LocalDate.of(2026, 1, 11);
        transaction.confirm(effectiveDate);
        assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.CONFIRMED);
        assertThat(transaction.getEffectiveDate()).isEqualTo(effectiveDate);

        transaction.undoConfirmation();
        assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.PENDING);
        assertThat(transaction.getEffectiveDate()).isNull();
    }
        @Test
    void shouldRejectInvalidData() {
        assertThatThrownBy(() -> new Transaction(
                "Mercado", BigDecimal.ZERO, TransactionType.EXPENSE,
                LocalDate.of(2026, 1, 10), null, null, null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
