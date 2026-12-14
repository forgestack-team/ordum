package br.com.ordum.dto;

import br.com.ordum.domain.Category;
import br.com.ordum.domain.TransactionType;

import java.util.UUID;

/**
 * Dados da categoria devolvidos pela API.
 */
public record CategoryResponse(
        UUID id,
        String name,
        TransactionType type
) {

    // Converte a entidade persistida para o formato da resposta.
    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getType()
        );
    }
}