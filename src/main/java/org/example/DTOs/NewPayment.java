package org.example.DTOs;

import java.math.BigDecimal;

public class NewPayment {

    private Long recipientId; // merchantId
    private Long payerId; // customerId
    private BigDecimal amount;
    private String paymentMethod;

    protected NewPayment() {}

    public Long getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(Long newRecipientId) {
        this.recipientId = newRecipientId;
    }
    public Long getPayerId() {
        return payerId;
    }

    public void setPayerId(Long newPayerId) {
        this.payerId = newPayerId;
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
