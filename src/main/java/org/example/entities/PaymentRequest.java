package org.example.entities;

import jakarta.persistence.*;
import org.example.enums.PayRequestStatus;
import org.example.enums.PaymentMethod;
import org.hibernate.generator.EventType;

import org.hibernate.annotations.Generated;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payment_requests", schema = "payment_system")
public class PaymentRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pay_request_id", nullable = false, updatable = false)
    private Long payRequestId;

    @Column(name = "external_reference", unique = true, updatable = false, nullable = false)
    private UUID externalReference;

    @Generated(event = EventType.INSERT)
    @Column(name = "status", length = 20, nullable = false)
    private PayRequestStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "recipient_id",
            referencedColumnName = "merchant_id",
            nullable = false,
            updatable = false
    )
    private Merchant recipient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "sender_id",
            referencedColumnName = "customer_id",
            nullable = false,
            updatable = false
    )
    private Customer sender;

    @Column(name = "amount", updatable = false, nullable = false)
    private BigDecimal amount;

    @Column(name = "payment_method", updatable = false, nullable = false, length = 20)
    private PaymentMethod paymentMethod;

    @Generated(event = EventType.INSERT)
    @Column(name = "created_at", nullable = false, updatable = false, insertable = false)
    private LocalDateTime createdAt;

    @Generated(event = EventType.INSERT)
    @Column(name = "expiration_date", nullable = false, updatable = false, insertable = false)
    private LocalDateTime expirationDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "payment_id",
            nullable = false,
            updatable = false
    )
    private Payment payment;

    protected PaymentRequest() {
    }

    public PaymentRequest(Payment payment, Merchant recipient, Customer sender,
                          BigDecimal amount, PaymentMethod paymentMethod) {
        this.payment = payment;
        this.recipient = recipient;
        this.sender = sender;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.externalReference = UUID.randomUUID();
    }

    public Long getPayRequestId() {
        return payRequestId;
    }

    public UUID getExternalReference() {
        return externalReference;
    }

    public void setExternalReference(UUID newExternalReference) {
        this.externalReference = newExternalReference;
    }

    public PayRequestStatus getStatus() {
        return status;
    }

    public void setStatus(PayRequestStatus newStatus) {
        this.status = newStatus;
    }

    public Merchant getRecipient() {
        return recipient;
    }

    public void setRecipient(Merchant newRecipient) {
        this.recipient = newRecipient;
    }

    public Customer getSender() {
        return sender;
    }

    public void setSender(Customer newSender) {
        this.sender = newSender;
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

    public LocalDateTime getExpirationDate() {
        return expirationDate;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod newPaymentMethod) {
        this.paymentMethod = newPaymentMethod;
    }
}


