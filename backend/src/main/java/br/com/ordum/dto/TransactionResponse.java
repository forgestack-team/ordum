package br.com.ordum.dto;

import br.com.ordum.domain.PaymentMethod;
import br.com.ordum.domain.Transaction;
import br.com.ordum.domain.TransactionStatus;
import br.com.ordum.domain.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Dados de saída de um lançamento financeiro.
 */
public record TransactionResponse(
        UUID id,
        String description,
        BigDecimal amount,
        TransactionType type,
        TransactionStatus status,
        LocalDate expectedDate,
        LocalDate effectiveDate,
        PaymentMethod paymentMethod,
        String counterparty,
        UUID accountId,
        String accountName,
        UUID categoryId,
        String categoryName,
        Instant createdAt,
        Instant updatedAt
) {
    public static TransactionResponse from(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getDescription(),
                transaction.getAmount(),
                transaction.getType(),
                transaction.getStatus(),
                transaction.getExpectedDate(),
                transaction.getEffectiveDate(),
                transaction.getPaymentMethod(),
                transaction.getCounterparty(),
                transaction.getAccount().getId(),
                transaction.getAccount().getName(),
                transaction.getCategory().getId(),
                transaction.getCategory().getName(),
                transaction.getCreatedAt(),
                transaction.getUpdatedAt()
        );
    }
}
