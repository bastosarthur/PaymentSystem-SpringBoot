package org.example.dto.requests;

import jakarta.validation.constraints.*;
import org.example.dto.ValidationPatterns;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CompletedPaymentRequest {

    @NotNull(message = "Error: payment Request ID is required")
    @Min(value = 1000000, message = "Error: invalid payment request format.")
    private Long payRequestId;

    @NotNull(message = "Error: bank transaction ID is required.")
    @Min(value = 100000000, message = "Error: invalid bank transaction ID format.")
    private Long bankTransactionId;

    @NotNull(message = "Error: sender account number is required.")
    @Min(value = 10000000, message = "Error: invalid sender account number format.")
    private Long senderAccNumber;

    @NotNull(message = "Error: recipient account number is required.")
    @Min(value = 10000000, message = "Error: invalid recipient account number format.")
    private Long recipientAccNumber;

    @NotNull(message = "Error: amount is required.")
    @Positive(message = "Error: amount must be positive.")
    private BigDecimal amount;

    @NotNull(message = "Error: status is required.")
    @Pattern(regexp = "^(APPROVED)$", message = "Error: invalid status.")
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
