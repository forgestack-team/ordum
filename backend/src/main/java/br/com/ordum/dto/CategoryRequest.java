package br.com.ordum.dto;

import br.com.ordum.domain.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Dados recebidos para cadastrar uma categoria.
 */
public record CategoryRequest(

        // Rejeita nome nulo, vazio ou composto apenas por espaços.
        @NotBlank(message = "O nome da categoria é obrigatório.")
        @Size(max = 80, message = "O nome da categoria deve ter até 80 caracteres.")
        String name,

        // Exige que a categoria indique receita ou despesa.
        @NotNull(message = "O tipo da categoria é obrigatório.")
        TransactionType type
) {
}