package org.example.Entities;

import jakarta.persistence.*;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "payments", schema = "payment_system")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long paymentId;

    @OneToMany(mappedBy = "payment")
    private List<PaymentRequest> paymentRequests = new ArrayList<>();

    @Generated(event = EventType.INSERT)
    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Generated(event = EventType.INSERT)
    @Column(name = "created_at", nullable = false, updatable = false, insertable = false)
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    protected Payment() {}

    public Payment(PaymentRequest paymentRequest) {
        this.paymentRequests.add(paymentRequest);
        paymentRequest.setPayment(this);
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long newPaymentId) {
        this.paymentId = newPaymentId;
    }

    public List<PaymentRequest> getPaymentRequestList() {
        return paymentRequests;
    }

    public void addPaymentRequest(PaymentRequest newPaymentRequest) {
        this.paymentRequests.add(newPaymentRequest);
        newPaymentRequest.setPayment(this);
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String newStatus) {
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
