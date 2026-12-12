package org.example.dto.requests;

import jakarta.validation.constraints.*;
import org.example.dto.ValidationPatterns;
import org.example.exceptions.InvalidCredentialsException;

public class MerchantUpdateRequest {

    @NotNull(message = InvalidCredentialsException.INVALID_CREDENTIALS_MSG)
    @Min(value = 1000, message = InvalidCredentialsException.INVALID_CREDENTIALS_MSG)
    private Long merchantId;

    @NotBlank(message = InvalidCredentialsException.INVALID_CREDENTIALS_MSG)
    @Pattern(regexp = ValidationPatterns.PASSWORD_REGEX, message = InvalidCredentialsException.INVALID_CREDENTIALS_MSG)
    private String password;

    @Pattern(regexp = ValidationPatterns.NAME_REGEX, message = ValidationPatterns.INVALID_BUSINESS_NAME_FORMAT_MESSAGE)
    private String name;

    @Pattern(regexp = ValidationPatterns.CNPJ_REGEX, message = ValidationPatterns.INVALID_CNPJ_FORMAT_MESSAGE)
    private String cnpj;

    @Pattern(regexp = ValidationPatterns.EMAIL_REGEX, message = ValidationPatterns.INVALID_EMAIL_FORMAT_MESSAGE)
    private String email;

    @Pattern(regexp = ValidationPatterns.PHONE_REGEX, message = ValidationPatterns.INVALID_PHONE_FORMAT_MESSAGE)
    private String phone;

    @Pattern(regexp = ValidationPatterns.ACC_NUMBER_REGEX, message = ValidationPatterns.INVALID_ACCOUNT_FORMAT_MESSAGE)
    private String accountNumber;

    @Pattern(regexp = ValidationPatterns.PASSWORD_REGEX, message = ValidationPatterns.INVALID_NEW_PASSWORD_FORMAT_MESSAGE)
    private String newPassword;

    protected MerchantUpdateRequest() {}

    public Long getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(Long newMerchantId) {
        this.merchantId = newMerchantId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String newPassword) {
        this.password = newPassword;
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

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String newCnpj) {
        this.cnpj = newCnpj;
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

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
