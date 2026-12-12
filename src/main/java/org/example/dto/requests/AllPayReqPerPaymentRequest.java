package org.example.dto.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class AllPayReqPerPaymentRequest {

    @NotNull(message = "Payment ID is required.")
    @Min(value = 500000, message = "Error: Invalid payment ID format.")
    private Long paymentId;

    @Min(value = 1000, message = "Error: invalid merchant ID format.")
    private Long merchantId;

    @Min(value = 10000, message = "Error: Invalid customer ID format.")
    private Long customerId;

    protected AllPayReqPerPaymentRequest() {}

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long newPaymentId) {
        this.paymentId = newPaymentId;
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

    public void setCustomerId(Long newCustomerId) {
        this.customerId = newCustomerId;
    }


}
