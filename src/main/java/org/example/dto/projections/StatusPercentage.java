package org.example.dto.projections;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({
        "status",
        "percentage"
})

public interface StatusPercentage {
    String getStatus();
    Double getPercentage();
}
