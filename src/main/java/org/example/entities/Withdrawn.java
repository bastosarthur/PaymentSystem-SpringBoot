package org.example.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;

import org.example.enums.WithdrawStatus;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "withdrawals", schema = "payment_system")
public class Withdrawn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "withdraw_id")
    private Long withdrawnId;

    @Column(name = "external_reference", unique = true, nullable = false, updatable = false)
    private UUID externalReference;

    @Column(name = "status", nullable = false)
    private WithdrawStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_id", referencedColumnName = "merchant_id",
            nullable = false, updatable = false)
    private Merchant merchant;

    @Column(name = "recipient_account", nullable = false, updatable = false)
    private Long recipientAccNumber;

    @Column(name = "amount", nullable = false, updatable = false)
    private BigDecimal amount;

    @Generated(event = EventType.INSERT)
    @Column(name = "created_at", nullable = false, updatable = false, insertable = false)
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    protected Withdrawn() {}

    public Withdrawn(WithdrawStatus status, Merchant merchant, Long recipientAccNumber, BigDecimal amount) {
        this.status = status;
        this.merchant = merchant;
        this.recipientAccNumber = recipientAccNumber;
        this.amount = amount;
    }

    public Long getWithdrawnId() {
        return withdrawnId;
    }

    public void setWithdrawnId(Long newWithdrawnId) {
        this.withdrawnId = newWithdrawnId;
    }

    public UUID getExternalReference() {
        return externalReference;
    }

    public void setExternalReference(UUID newExternalReference) {
        this.externalReference = newExternalReference;
    }

    public WithdrawStatus getStatus() {
        return status;
    }

    public void setStatus(WithdrawStatus newStatus) {
        this.status = newStatus;
    }

    public Merchant getMerchant() {
        return merchant;
    }

    public void setMerchant(Merchant newMerchant) {
        this.merchant = newMerchant;
    }

    public Long getRecipientAccNumber() {
        return recipientAccNumber;
    }

    public void setRecipientAccNumber(Long newAccNumber) {
        this.recipientAccNumber = newAccNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal newAmount) {
        this.amount = newAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime newCompletedAt) {
        this.completedAt = newCompletedAt;
    }
}
