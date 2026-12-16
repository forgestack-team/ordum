package br.com.ordum.dto;

import java.time.LocalDate;

/**
 * Dados opcionais para confirmação manual de um lançamento.
 */
public record TransactionConfirmRequest(
        LocalDate effectiveDate
) {
}
