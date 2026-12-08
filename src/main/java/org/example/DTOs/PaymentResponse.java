package org.example.DTOs;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PaymentResponse {

    private Long paymentId;
    BigDecimal amount;
    private LocalDateTime completedAt;
    private PayReqResponse payRequest;

    protected PaymentResponse() {}

    public PaymentResponse(Long paymentId, BigDecimal amount, PayReqResponse payRequest) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.payRequest = payRequest;
    }

    public PaymentResponse(Long paymentId, BigDecimal amount, LocalDateTime completedAt, PayReqResponse payRequest) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.completedAt = completedAt;
        this.payRequest = payRequest;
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

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime newCompletedAt) {
        this.completedAt = newCompletedAt;
    }


}
