package org.example.entities;

import jakarta.persistence.*;
import org.example.enums.PaymentStatus;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "payments", schema = "payment_system")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long paymentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false, updatable = false)
    private Customer sender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_id", nullable = false, updatable = false)
    private Merchant recipient;

    @Column(name = "amount", nullable = false, updatable = false)
    private BigDecimal amount;

    @OneToMany(mappedBy = "payment")
    private List<PaymentRequest> paymentRequests = new ArrayList<>();

    @Generated(event = EventType.INSERT)
    @Column(name = "status", nullable = false, length = 20)
    private PaymentStatus status;

    @Generated(event = EventType.INSERT)
    @Column(name = "created_at", nullable = false, updatable = false, insertable = false)
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    protected Payment() {}

    public Payment(Customer sender, Merchant recipient, BigDecimal amount) {
        this.sender = sender;
        this.recipient = recipient;
        this.amount = amount;
    }

    public Payment(PaymentRequest paymentRequest) {
        this(paymentRequest.getSender(), paymentRequest.getRecipient(), paymentRequest.getAmount());
        this.paymentRequests.add(paymentRequest);
        paymentRequest.setPayment(this);
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long newPaymentId) {
        this.paymentId = newPaymentId;
    }

    public Customer getSender() {
        return sender;
    }

    public void setSender(Customer newSender) {
        this.sender = newSender;
    }

    public Merchant getRecipient() {
        return recipient;
    }

    public void setRecipient(Merchant newRecipient) {
        this.recipient = newRecipient;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal newAmount) {
        this.amount = newAmount;
    }

    public List<PaymentRequest> getPaymentRequestList() {
        return paymentRequests;
    }

    public void addPaymentRequest(PaymentRequest newPaymentRequest) {
        this.paymentRequests.add(newPaymentRequest);
        newPaymentRequest.setPayment(this);
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus newStatus) {
        this.status = newStatus;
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
