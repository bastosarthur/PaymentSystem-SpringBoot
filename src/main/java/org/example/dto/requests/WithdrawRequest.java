package org.example.dto.requests;

import jakarta.validation.constraints.*;
import org.example.dto.ValidationPatterns;
import org.example.exceptions.InvalidCredentialsException;

import java.math.BigDecimal;

public class WithdrawRequest {

    @NotNull(message = ValidationPatterns.INVALID_CREDENTIALS_MESSAGE)
    @Min(value = 1000, message = ValidationPatterns.INVALID_CREDENTIALS_MESSAGE)
    private Long merchantId;

    @NotNull(message = "Error: amount is required.")
    @Positive
    @Digits(integer = 13, fraction = 2)
    @DecimalMin("0.01")
    private BigDecimal amount;

    @NotBlank(message = ValidationPatterns.INVALID_CREDENTIALS_MESSAGE)
    private String password;

    protected WithdrawRequest() {
    }

    public Long getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(Long newMerchantId) {
        this.merchantId = newMerchantId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal newAmount) {
        this.amount = newAmount;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String newPassword) {
        this.password = newPassword;
    }
}
