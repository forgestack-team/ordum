package br.com.ordum.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class AccountTest {

    private static final LocalDate DATA = LocalDate.of(2026, 12, 1);

    @Test
    void saldoInicialAusenteViraZero() {
        var conta = new Account("Carteira", "Dinheiro físico", AccountType.CASH, null, true, DATA);

        assertEquals(new BigDecimal("0.00"), conta.getInitialBalance());
    }

    @Test
    void recusaMaisDeDuasCasas() {
        assertThrows(IllegalArgumentException.class, () -> new Account("Carteira", "Dinheiro físico", AccountType.CASH, new BigDecimal("10.001"), true, DATA));
    }
}
