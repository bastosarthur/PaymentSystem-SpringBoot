package org.example.dto.requests;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CompletedPaymentRequest {

    private String authorizationToken;
    private Long payRequestId;
    private Long bankTransactionId;
    private Long senderAccNumber;
    private Long recipientAccNumber;
    private BigDecimal amount;
    private String status;
    private LocalDateTime completedAt = LocalDateTime.now();

    protected CompletedPaymentRequest() {}

    public Long getBankTransactionId() {
        return bankTransactionId;
    }

    public void setBankTransactionId(Long newBankTransactionId) {
        this.bankTransactionId = newBankTransactionId;
    }

    public Long getPayRequestId() {
        return payRequestId;
    }

    public void setPayRequestId(Long newPayRequestId) {
        this.payRequestId = newPayRequestId;
    }

    public Long getSenderAccNumber() {
        return senderAccNumber;
    }

    public void setSenderAccNumber(Long newSenderAccNumber) {
        this.senderAccNumber = newSenderAccNumber;
    }

    public Long getRecipientAccNumber() {
        return recipientAccNumber;
    }

    public void setRecipientAccNumber(Long newRecipientAccNumber) {
        this.recipientAccNumber = newRecipientAccNumber;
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

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime newCompletedAt) {
        this.completedAt = newCompletedAt;
    }
}
