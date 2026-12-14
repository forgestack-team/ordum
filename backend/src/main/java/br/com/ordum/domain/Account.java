package br.com.ordum.domain;


import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Generated;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @Generated
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "institution", nullable = false, length = 100)
    private String institution;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private AccountType type;

    @Column(name = "initial_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal initialBalance;

    @Column(name = "visible_in_dashboard", nullable = false)
    private boolean visibleInDashboard;

    @Column(name = "reference_date", nullable = false)
    private LocalDate referenceDate;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Account() {}

    public Account(String name, String institution, AccountType type, BigDecimal initialBalance, boolean visibleInDashboard, LocalDate referenceDate ) {
        apply(name, institution, type, initialBalance, visibleInDashboard, referenceDate);
    }

    public void update(String name, String institution, AccountType type, BigDecimal initialBalance, boolean visibleInDashboard, LocalDate referenceDate ) {
        apply(name, institution, type, initialBalance, visibleInDashboard, referenceDate);
    }

    private void apply(String name, String institution, AccountType type, BigDecimal initialBalance, boolean visibleInDashboard, LocalDate referenceDate) {
        String validName = requireText(name, "O nome da conta");
        String validInstitution = requireText(institution, "A instituição da conta");

        if (type == null) {
            throw new IllegalArgumentException("O tipo da conta é obrigatório");
        }

        BigDecimal balance = initialBalance == null ? BigDecimal.ZERO : initialBalance;
        if (balance.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("O saldo inicial deve ter no máximo duas casas decimais");
        }

        if (referenceDate == null) {
            throw new IllegalArgumentException("A data de referência é obrigatória");
        }

        this.name = validName;
        this.institution = validInstitution;
        this.type = type;
        this.initialBalance = balance.setScale(2);
        this.visibleInDashboard = visibleInDashboard;
        this.referenceDate = referenceDate;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " é obrigatório");
        }

        if (value.length() > 100) {
            throw  new IllegalArgumentException(field + " deve ter até 100 caracteres");
        }

        return value;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getInstitution() {
        return institution;
    }

    public AccountType getType() {
        return type;
    }

    public BigDecimal getInitialBalance() {
        return initialBalance;
    }

    public boolean isVisibleInDashboard() {return visibleInDashboard;}

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public LocalDate getReferenceDate() {
        return referenceDate;
    }
}
