package br.com.ordum.dto;

import br.com.ordum.domain.PaymentMethod;
import br.com.ordum.domain.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Digits;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Dados de entrada para cadastro e edição de lançamentos financeiros.
 */
public record TransactionRequest(
        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres.")
        String description,

        @NotNull(message = "O valor é obrigatório.")
        @Positive(message = "O valor deve ser positivo.")
        @Digits(integer = 17, fraction = 2, message = "O valor deve ter no máximo duas casas decimais.")
        BigDecimal amount,

        @NotNull(message = "O tipo do lançamento é obrigatório.")
        TransactionType type,

        @NotNull(message = "A conta é obrigatória.")
        UUID accountId,

        @NotNull(message = "A categoria é obrigatória.")
        UUID categoryId,

        @NotNull(message = "A data prevista é obrigatória.")
        LocalDate expectedDate,

        PaymentMethod paymentMethod,

        @Size(max = 150, message = "O remetente/destinatário deve ter no máximo 150 caracteres.")
        String counterparty
) {
}
