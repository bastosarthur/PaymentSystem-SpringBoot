package org.example.dto.responses;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({
        "paymentId",
        "payRequestId",
        "customerId",
        "merchantId",
        "status",
        "amount",
        "paymentMethod",
        "createdAt",
        "completedAt",
        "expirationDate"
})

public class PayReqResponse {

    private Long paymentId;
    private Long payRequestId;
    private String status;
    private Long merchantId;
    private Long customerId;
    private BigDecimal amount;
    private String paymentMethod;
    private LocalDateTime createdAt;
    private LocalDateTime expirationDate;
    private LocalDateTime completedAt;
    private String pixCopiaECola;
    private String boletoCode;

    protected PayReqResponse() {}

    public PayReqResponse(Long paymentId, Long payRequestId, String status, Long merchantId,
                          Long customerId, BigDecimal amount, String paymentMethod, LocalDateTime createdAt,
                          LocalDateTime expirationDate) {
        this.paymentId = paymentId;
        this.payRequestId = payRequestId;
        this.status = status;
        this.merchantId = merchantId;
        this.customerId = customerId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.createdAt = createdAt;
        this.expirationDate = expirationDate;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long newPaymentId) {
        this.paymentId = newPaymentId;
    }

    public Long getPayRequestId() {
        return payRequestId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String newStatus) {
        this.status = newStatus;
    }

    public Long getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(Long newMerchantId) {
        this.merchantId = newMerchantId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal newAmount) {
        this.amount = newAmount;
    }

    public void setCustomerId(Long newCustomerId) {
        this.customerId = newCustomerId;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String newPaymentMethod) {
        this.paymentMethod = newPaymentMethod;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime newCreatedAt) {
        this.createdAt = newCreatedAt;
    }

    public LocalDateTime getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDateTime newExpirationDate) {
        this.expirationDate = newExpirationDate;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime newCompletedAt) {
        this.completedAt = newCompletedAt;
    }







}
