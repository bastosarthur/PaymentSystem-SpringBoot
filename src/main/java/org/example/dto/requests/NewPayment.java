package org.example.dto.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.DecimalMin;
import org.example.enums.PaymentMethod;

import java.math.BigDecimal;

public class NewPayment {

    @NotNull(message = "Recipient ID is required.")
    @Min(value = 1000, message = "Invalid Recipient ID format.")
    private Long recipientId; // merchantId

    @NotNull(message = "Payer ID is required.")
    @Min(value = 10000, message = "Invalid Payer ID format.")
    private Long payerId; // customerId

    @NotNull(message = "Amount is required.")
    @Digits(integer = 13, fraction = 2, message = "Invalid amount format.")
    @DecimalMin(value = "0.01", inclusive = true, message = "Amount must be at least 0.01.")
    private BigDecimal amount;

    @NotBlank(message = "Payment method is required.")
    @Pattern(regexp = "^(PIX|BOLETO|CARD)$", message = "Payment method must be PIX, BOLETO or CARD.")
    private PaymentMethod paymentMethod;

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

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod newPaymentMethod) {
        this.paymentMethod = newPaymentMethod;
    }
}
