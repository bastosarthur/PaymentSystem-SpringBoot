package org.example.dto.requests;

import jakarta.validation.constraints.*;
import org.example.enums.PaymentMethod;

public class NewPayReqForExistingPayment {

    @NotNull(message = "Merchant ID is required.")
    @Min(value = 1000, message = "Error: invalid merchant ID format.")
    private Long merchantId;

    @NotNull(message = "Payment ID is required.")
    @Min(value = 500000, message = "Error: Invalid payment ID format.")
    private Long paymentId;

    @NotBlank(message = "Payment method is required.")
    @Pattern(regexp = "^(PIX|BOLETO|CREDIT CARD)$", message = "Error: Invalid payment method.")
    private PaymentMethod paymentMethod;

    protected NewPayReqForExistingPayment() {}

    public Long getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(Long newMerchantId) {
        this.merchantId = newMerchantId;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long newPaymentId) {
        this.paymentId = newPaymentId;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod newPaymentMethod) {
        this.paymentMethod = newPaymentMethod;
    }
}
