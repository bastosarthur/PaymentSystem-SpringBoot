package org.example.dto.responses;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentResponse {

    private Long paymentId;
    private BigDecimal amount;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private PayReqResponse payRequest;

    protected PaymentResponse() {}

    public PaymentResponse(Long paymentId, BigDecimal amount, PayReqResponse payRequest) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.payRequest = payRequest;
    }

    public PaymentResponse(Long paymentId, BigDecimal amount, String status, LocalDateTime createdAt,
                           LocalDateTime completedAt, PayReqResponse payRequest) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
        this.completedAt = completedAt;
        this.payRequest = payRequest;
    }

    public PaymentResponse(Long paymentId, BigDecimal amount, String status, LocalDateTime createdAt,
                           LocalDateTime completedAt) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
        this.completedAt = completedAt;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long newPaymentId) {
        this.paymentId = newPaymentId;
    }

    public PayReqResponse getPayRequest() {
        return payRequest;
    }

    public void setPayRequest(PayReqResponse newPayRequest) {
        this.payRequest = newPayRequest;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal newAmount) {
        this.amount = newAmount;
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

    public void setCreatedAt(LocalDateTime newCreatedAt) {
        this.createdAt = newCreatedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime newCompletedAt) {
        this.completedAt = newCompletedAt;
    }


}
