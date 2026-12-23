package org.example.dto.responses;

import org.example.enums.WithdrawStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class WithdrawResponse {

    private Long withdrawId;
    private Long bankTransactionId;
    private BigDecimal amount;
    private Long merchantId;
    private Long merchantAccNumber;
    private WithdrawStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    protected WithdrawResponse() {}

    public WithdrawResponse(Long withdrawId, Long bankTransactionId, BigDecimal amount, Long merchantId,
                            Long merchantAccNumber, WithdrawStatus status, LocalDateTime createdAt, LocalDateTime completedAt) {
        this.withdrawId = withdrawId;
        this.bankTransactionId = bankTransactionId;
        this.amount = amount;
        this.merchantId = merchantId;
        this.merchantAccNumber = merchantAccNumber;
        this.status = status;
        this.createdAt = createdAt;
        this.completedAt = completedAt;
    }

    public Long getWithdrawId() {
        return withdrawId;
    }

    public void setWithdrawId(Long newWithdrawId) {
        this.withdrawId = newWithdrawId;
    }

    public Long getBankTransactionId() {
        return bankTransactionId;
    }

    public void setBankTransactionId(Long newBankTransactionId) {
        this.bankTransactionId = newBankTransactionId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal newAmount) {
        this.amount = newAmount;
    }

    public Long getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(Long newMerchantId) {
        this.merchantId = newMerchantId;
    }

    public Long getMerchantAccNumber() {
        return merchantAccNumber;
    }

    public void setMerchantAccNumber(Long newMerchantAccNumber) {
        this.merchantAccNumber = newMerchantAccNumber;
    }

    public WithdrawStatus getStatus() {
        return status;
    }

    public void setStatus(WithdrawStatus newStatus) {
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
