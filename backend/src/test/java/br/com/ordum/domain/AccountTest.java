package br.com.ordum.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Regras da conta verificadas só em memória, sem Spring e sem banco.
 */
class AccountTest {

    private static final LocalDate DATA = LocalDate.of(2026, 12, 1);

    @Test
    void guardaOsDadosInformados() {
        var conta = new Account("Principal", "Nubank", AccountType.CHECKING, new BigDecimal("250.75"), false, DATA);

        assertEquals("Principal", conta.getName());
        assertEquals("Nubank", conta.getInstitution());
        assertEquals(AccountType.CHECKING, conta.getType());
        assertEquals(new BigDecimal("250.75"), conta.getInitialBalance());
        assertEquals(false, conta.isVisibleInDashboard());
        assertEquals(DATA, conta.getReferenceDate());
    }

    // Um teste parametrizado roda uma vez para cada valor: nulo, vazio e só espaços.
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void recusaNomeEmBranco(String nome) {
        assertThrows(IllegalArgumentException.class, () -> conta(nome, "Nubank"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void recusaInstituicaoEmBranco(String instituicao) {
        assertThrows(IllegalArgumentException.class, () -> conta("Principal", instituicao));
    }

    @Test
    void aceitaNomeEInstituicaoComCemCaracteres() {
        var texto = "a".repeat(100);

        var conta = conta(texto, texto);

        assertEquals(texto, conta.getName());
        assertEquals(texto, conta.getInstitution());
    }

    @Test
    void recusaNomeComMaisDeCemCaracteres() {
        assertThrows(IllegalArgumentException.class, () -> conta("a".repeat(101), "Nubank"));
    }

    @Test
    void recusaInstituicaoComMaisDeCemCaracteres() {
        assertThrows(IllegalArgumentException.class, () -> conta("Principal", "a".repeat(101)));
    }

    @Test
    void recusaTipoAusente() {
        assertThrows(IllegalArgumentException.class,
                () -> new Account("Principal", "Nubank", null, BigDecimal.ZERO, true, DATA));
    }

    @Test
    void recusaDataDeReferenciaAusente() {
        assertThrows(IllegalArgumentException.class,
                () -> new Account("Principal", "Nubank", AccountType.CHECKING, BigDecimal.ZERO, true, null));
    }

    @Test
    void saldoInicialAusenteViraZero() {
        assertEquals(new BigDecimal("0.00"), comSaldo(null).getInitialBalance());
    }

    @Test
    void aceitaSaldoNegativo() {
        assertEquals(new BigDecimal("-30.00"), comSaldo(new BigDecimal("-30")).getInitialBalance());
    }

    @Test
    void aceitaZerosExtrasEGuardaDuasCasas() {
        assertEquals(new BigDecimal("10.10"), comSaldo(new BigDecimal("10.100")).getInitialBalance());
    }

    @Test
    void recusaSaldoComMaisDeDuasCasas() {
        assertThrows(IllegalArgumentException.class, () -> comSaldo(new BigDecimal("10.001")));
    }

    @Test
    void atualizaOsDados() {
        var conta = conta("Principal", "Nubank");
        var novaData = LocalDate.of(2026,11,1);

        conta.update("Reserva", "Itau", AccountType.SAVINGS, new BigDecimal("99.90"), false, novaData);

        assertEquals("Reserva", conta.getName());
        assertEquals("Itau", conta.getInstitution());
        assertEquals(AccountType.SAVINGS, conta.getType());
        assertEquals(new BigDecimal("99.90"), conta.getInitialBalance());
        assertFalse(conta.isVisibleInDashboard());
        assertEquals(novaData, conta.getReferenceDate());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void atualizacaoRecusaNomeEmBranco(String nome) {
        var conta = conta("Principal", "Nubank");

        assertThrows(IllegalArgumentException.class, () -> conta.update(nome, "Nubank", AccountType.CHECKING, BigDecimal.ZERO, true, DATA));
    }

    @Test
    void atualizacaoInvalidaNaoAlteraNada(){
        var conta = conta("Principal", "Nubank");

        assertThrows(IllegalArgumentException.class, () -> conta.update("Outro nome", "Nubank", null, BigDecimal.ZERO, true, DATA));

        assertEquals("Principal", conta.getName());
        assertEquals("Nubank", conta.getInstitution());
    }

    private static Account conta(String nome, String instituicao) {
        return new Account(nome, instituicao, AccountType.CHECKING, BigDecimal.ZERO, true, DATA);
    }

    private static Account comSaldo(BigDecimal saldo) {
        return new Account("Carteira", "Dinheiro físico", AccountType.CASH, saldo, true, DATA);
    }
}
