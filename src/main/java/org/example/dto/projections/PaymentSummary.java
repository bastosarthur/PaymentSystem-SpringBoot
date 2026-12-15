package org.example.dto.projections;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.example.dto.responses.PayReqResponse;

@JsonPropertyOrder({
        "paymentId",
        "customerId",
        "merchantId",
        "amount",
        "status",
        "createdAt",
        "completedAt",
})

public interface PaymentSummary {

    Long getPaymentId();

    Long getCustomerId();

    Long getMerchantId();

    BigDecimal getAmount();

    String getStatus();

    LocalDateTime getCreatedAt();

    LocalDateTime getCompletedAt();
}
