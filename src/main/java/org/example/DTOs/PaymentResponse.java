package org.example.DTOs;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentResponse {

    private Long paymentId;
    private Long payRequestId;
    LocalDateTime payRequestExpiration;
    BigDecimal amount;
    private String paymentMethod;
    private String pixCopiaECola;
    private String boletoCode;

    protected PaymentResponse() {}

    public PaymentResponse(Long paymentId, Long payRequestId, LocalDateTime payRequestExpiration,
                           BigDecimal amount, String paymentMethod) {
        this.paymentId = paymentId;
        this.payRequestId = payRequestId;
        this.payRequestExpiration = payRequestExpiration;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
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

    public void setPayRequestId(Long newPayRequestId) {
        this.payRequestId = newPayRequestId;
    }

    public LocalDateTime getExpirationDate() {
        return payRequestExpiration;
    }

    public void setExpirationDate(LocalDateTime newExpirationDate) {
        this.payRequestExpiration = newExpirationDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal newAmount) {
        this.amount = newAmount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String newPaymentMethod) {
        this.paymentMethod = newPaymentMethod;
    }
}
