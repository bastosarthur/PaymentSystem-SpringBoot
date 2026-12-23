package org.example.dto.projections;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.example.enums.PaymentStatus;

@JsonPropertyOrder({
        "status",
        "average"
})

public interface StatusAverage {

    PaymentStatus getStatus();
    BigDecimal getAverage();
}
