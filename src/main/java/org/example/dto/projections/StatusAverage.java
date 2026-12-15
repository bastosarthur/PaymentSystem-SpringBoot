package org.example.dto.projections;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({
        "status",
        "average"
})

public interface StatusAverage {

    String getStatus();
    BigDecimal getAverage();
}
