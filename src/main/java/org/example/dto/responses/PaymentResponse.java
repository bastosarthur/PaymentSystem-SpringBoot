package org.example.dto.responses;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({
        "paymentId",
        "senderId",
        "recipientId",
        "amount",
        "status",
        "createdAt",
        "completedAt",
        "payRequest"
})

public class PaymentResponse {

    private Long paymentId;
    private Long senderId;
    private Long recipientId;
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

    public PaymentResponse(Long paymentId, Long senderId, Long recipientId, BigDecimal amount, String status,
                           LocalDateTime createdAt, LocalDateTime completedAt, PayReqResponse payRequest) {
        this.paymentId = paymentId;
        this.senderId = senderId;
        this.recipientId = recipientId;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
        this.completedAt = completedAt;
        this.payRequest = payRequest;
    }

    public PaymentResponse(Long paymentId, Long senderId, Long recipientId, BigDecimal amount, String status,
                           LocalDateTime createdAt, LocalDateTime completedAt) {
        this.paymentId = paymentId;
        this.senderId = senderId;
        this.recipientId = recipientId;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
        this.completedAt = completedAt;
    }

    public PaymentResponse(Long paymentId, Long senderId, Long recipientId, BigDecimal amount, String status,
                           LocalDateTime createdAt, PayReqResponse payRequest) {
        this.paymentId = paymentId;
        this.senderId = senderId;
        this.recipientId = recipientId;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
        this.payRequest = payRequest;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long newPaymentId) {
        this.paymentId = newPaymentId;
    }

    public Long getSenderId() {
        return senderId;
    }

    public void setSenderId(Long newSenderId) {
        this.senderId = newSenderId;
    }

    public Long getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(Long newRecipientId) {
        this.recipientId = newRecipientId;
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
