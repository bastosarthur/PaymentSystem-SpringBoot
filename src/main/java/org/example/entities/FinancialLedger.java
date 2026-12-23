package org.example.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.example.enums.LedgerType;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

@Entity
@Table(name = "financial_ledger", schema = "payment_system")
public class FinancialLedger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_id")
    private Long transactionId;

    @Column(name = "bank_transaction_id", nullable = false, updatable = false, unique = true)
    private Long bankTransactionId;

    @ManyToOne
    @JoinColumn(name = "merchant_id", updatable = false, nullable = false)
    private Merchant merchant;

    @Column(name = "type", updatable = false, nullable = false)
    private LedgerType type;

    @Column(name = "amount", nullable = false, updatable = false)
    private BigDecimal amount;

    @ManyToOne
    @JoinColumn(name = "payment_id", updatable = false)
    private Payment payment;

    @ManyToOne
    @JoinColumn(name = "withdraw_id", updatable = false)
    private Withdrawn withdrawn;

    @Generated(event = EventType.INSERT)
    @Column(name = "created_at", nullable = false, updatable = false, insertable = false)
    private LocalDateTime createdAt;

    protected FinancialLedger() {}

    public FinancialLedger(Long bankTransactionId, Merchant merchant, LedgerType type,
        BigDecimal amount, Payment payment) {
        this.bankTransactionId = bankTransactionId;
        this.merchant = merchant;
        this.type = type;
        this.amount = amount;
        this.payment = payment;
    }

    public FinancialLedger(Long bankTransactionId, Merchant merchant, LedgerType type,
                           BigDecimal amount, Withdrawn withdrawn) {
        this.bankTransactionId = bankTransactionId;
        this.merchant = merchant;
        this.type = type;
        this.amount = amount;
        this.withdrawn = withdrawn;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long newTransactionId) {
        this.transactionId = newTransactionId;
    }

    public Merchant getMerchant() {
        return merchant;
    }

    public void setMerchant(Merchant newMerchant) {
        this.merchant = newMerchant;
    }

    public LedgerType getType() {
        return type;
    }

    public void setType(LedgerType newType) {
        this.type = newType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal newAmount) {
        this.amount = newAmount;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment newPayment) {
        this.payment = newPayment;
    }

    public Withdrawn getWithdrawn() {
        return withdrawn;
    }

    public void setWithdrawn(Withdrawn newWithdrawn) {
        this.withdrawn = newWithdrawn;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
