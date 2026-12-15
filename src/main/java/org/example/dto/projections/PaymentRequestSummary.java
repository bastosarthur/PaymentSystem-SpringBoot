package org.example.dto.projections;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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

public interface PaymentRequestSummary {

        Long getPaymentId();

        Long getPayRequestId();

        Long getMerchantId();

        Long getCustomerId();

        String getStatus();

        BigDecimal getAmount();

        String getPaymentMethod();

        LocalDateTime getCreatedAt();

        LocalDateTime getCompletedAt();

        LocalDateTime getExpirationDate();
}
