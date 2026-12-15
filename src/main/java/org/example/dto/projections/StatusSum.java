package org.example.dto.projections;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;


@JsonPropertyOrder({
        "status",
        "sum"
})

public interface StatusSum {

    String getStatus();
    BigDecimal getSum();

}
