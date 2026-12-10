package org.example.dto.requests;

import java.math.BigDecimal;

public class WithdrawRequest {

    private String authenticationToken;
    private Long merchantId;
    private BigDecimal amount;
    private String password;

    protected WithdrawRequest() {
    }

    public String getAuthenticationToken() {
        return authenticationToken;
    }

    public void setAuthenticationToken(String newAuthenticationToken) {
        this.authenticationToken = newAuthenticationToken;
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
