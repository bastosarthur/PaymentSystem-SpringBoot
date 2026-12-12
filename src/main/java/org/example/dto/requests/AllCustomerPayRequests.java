package org.example.dto.requests;

import jakarta.validation.constraints.*;

public class AllCustomerPayRequests {

    @NotNull(message = "Error: customer ID is required.")
    @Min(value = 10000, message = "Error: invalid customer ID format.")
    private Long customerId;

    protected AllCustomerPayRequests() {}

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long newCustomerId) {
        this.customerId = newCustomerId;
    }

}
