package org.example.dto.projections;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.example.enums.PaymentStatus;

@JsonPropertyOrder({
        "status",
        "percentage"
})

public interface StatusPercentage {
    PaymentStatus getStatus();
    Double getPercentage();
}
