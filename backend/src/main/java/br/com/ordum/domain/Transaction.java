package br.com.ordum.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.Generated;
//import org.hibernate.generator.EventType;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entidade JPA que representa um lançamento financeiro (receita ou despesa).
 */
@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @Generated()
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "description", nullable = false, length = 255)
    private String description;

    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private TransactionType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TransactionStatus status = TransactionStatus.PENDING;

    @Column(name = "expected_date", nullable = false)
    private LocalDate expectedDate;

    @Column(name = "effective_date")
    private LocalDate effectiveDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", length = 20)
    private PaymentMethod paymentMethod;

    @Column(name = "counterparty", length = 150)
    private String counterparty;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private Instant updatedAt;

    protected Transaction() {
    }

        public Transaction(String description, BigDecimal amount, TransactionType type,
                       LocalDate expectedDate, PaymentMethod paymentMethod,
                       String counterparty, Account account, Category category) {
        apply(description, amount, type, expectedDate, paymentMethod, counterparty, account, category);
    }

    public void update(String description, BigDecimal amount, TransactionType type,
                       LocalDate expectedDate, PaymentMethod paymentMethod,
                       String counterparty, Account account, Category category) {
        apply(description, amount, type, expectedDate, paymentMethod, counterparty, account, category);
    }

    private void apply(String description, BigDecimal amount, TransactionType type,
                       LocalDate expectedDate, PaymentMethod paymentMethod,
                       String counterparty, Account account, Category category) {
        if (description == null || description.isBlank() || description.length() > 255) {
            throw new IllegalArgumentException("A descrição é obrigatória e deve ter até 255 caracteres.");
        }
        if (amount == null || amount.signum() <= 0 || amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("O valor deve ser positivo, com até duas casas decimais.");
        }
        if (type == null || expectedDate == null || account == null || category == null) {
            throw new IllegalArgumentException("Tipo, data prevista, conta e categoria são obrigatórios.");
        }
        if (counterparty != null && counterparty.length() > 150) {
            throw new IllegalArgumentException("O remetente/destinatário deve ter até 150 caracteres.");
        }

        this.description = description;
        this.amount = amount;
        this.type = type;
        this.expectedDate = expectedDate;
        this.paymentMethod = paymentMethod;
        this.counterparty = counterparty;
        this.account = account;
        this.category = category;
    }

    // @PrePersist
    // protected void onCreate() {
    //     Instant now = Instant.now();
    //     this.createdAt = now;
    //     this.updatedAt = now;
    //     if (this.status == null) {
    //         this.status = TransactionStatus.PENDING;
    //     }
    // }

    // @PreUpdate
    // protected void onUpdate() {
    //     this.updatedAt = Instant.now();
    // }

    public void confirm(LocalDate effectiveDate) {
        this.status = TransactionStatus.CONFIRMED;
        this.effectiveDate = effectiveDate != null ? effectiveDate : LocalDate.now();
    }

    public void undoConfirmation() {
        this.status = TransactionStatus.PENDING;
        this.effectiveDate = null;
    }

    public UUID getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    // public void setDescription(String description) {
    //     this.description = description;
    // }

    public BigDecimal getAmount() {
        return amount;
    }

    // public void setAmount(BigDecimal amount) {
    //     this.amount = amount;
    // }

    public TransactionType getType() {
        return type;
    }

    // public void setType(TransactionType type) {
    //     this.type = type;
    // }

    public TransactionStatus getStatus() {
        return status;
    }

    public LocalDate getExpectedDate() {
        return expectedDate;
    }

    // public void setExpectedDate(LocalDate expectedDate) {
    //     this.expectedDate = expectedDate;
    // }

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    // public void setPaymentMethod(PaymentMethod paymentMethod) {
    //     this.paymentMethod = paymentMethod;
    // }

    public String getCounterparty() {
        return counterparty;
    }

    // public void setCounterparty(String counterparty) {
    //     this.counterparty = counterparty;
    // }

    public Account getAccount() {
        return account;
    }

    // public void setAccount(Account account) {
    //     this.account = account;
    // }

    public Category getCategory() {
        return category;
    }

    // public void setCategory(Category category) {
    //     this.category = category;
    // }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
