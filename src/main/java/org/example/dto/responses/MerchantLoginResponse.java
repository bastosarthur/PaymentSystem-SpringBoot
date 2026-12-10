package org.example.dto.responses;

import java.time.LocalDateTime;

public class MerchantLoginResponse {

    private Long merchantId;
    private String cnpj;
    private String name;
    private String email;
    private String phone;
    private String accountNumber;
    private LocalDateTime createdAt;

    protected MerchantLoginResponse() {}

    public MerchantLoginResponse(Long merchantId, String cnpj, String name, String email, String phone,
                            String accountNumber, LocalDateTime createdAt) {
        this.merchantId = merchantId;
        this.cnpj = cnpj;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.accountNumber = accountNumber;
        this.createdAt = createdAt;
    }

    public Long getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(Long newMerchantId) {
        this.merchantId = newMerchantId;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String newCnpj) {
        this.cnpj = newCnpj;
    }

    public String getName() {
        return name;
    }

    public void setName(String newName) {
        this.name = newName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String newEmail) {
        this.email = newEmail;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String newPhone) {
        this.phone = newPhone;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String newAccountNumber) {
        this.accountNumber = newAccountNumber;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime newCreatedAt) {
        this.createdAt = newCreatedAt;
    }


}
