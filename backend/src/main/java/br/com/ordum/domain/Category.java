package br.com.ordum.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import org.hibernate.annotations.Generated;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * Representa a classificação de uma receita ou despesa.
 */

@Entity
@Table(name = "categories")
public class Category {

    // O banco gera o UUIDv7; o Hibernate recupera o identificador após a inserção.
    @Id
    @Generated
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    // Preenchido pelo Hibernate ao inserir o registro.
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    // Preenchido pelo Hibernate na inserção e nas atualizações.
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // Nome obrigatório, limitado a 80 caracteres na tabela.
    @Column(name = "name", nullable = false, length = 80)
    private String name;

    // Restringe a categoria aos tipos INCOME ou EXPENSE
    // Grava INCOME ou EXPENSE como texto no banco.
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private TransactionType type;

    // Permite que a JPA reconstrua a categoria ao consultar o banco.
    protected Category() {
    }

    // Cria uma categoria somente quando os dados são válidos.
    public Category(String name, TransactionType type) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome da categoria é obrigatório."
            );
        }

        if (name.length() > 80) {
            throw new IllegalArgumentException(
                    "O nome da categoria deve ter até 80 caracteres."
            );
        }

        if (type == null) {
            throw new IllegalArgumentException(
                    "O tipo da categoria é obrigatório."
            );
        }

        this.name = name;
        this.type = type;
    }

    // Permite consultar o nome da categoria.
    public String getName() {
        return name;
    }

    // Permite consultar o tipo da categoria.
    public TransactionType getType() {
        return type;
    }

    // Permite consultar o identificador após a persistência.
    public UUID getId() {
        return id;
    }

    // Permite consultar quando o registro foi criado.
    public Instant getCreatedAt() {
        return createdAt;
    }

    // Permite consultar quando o registro foi atualizado.
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
