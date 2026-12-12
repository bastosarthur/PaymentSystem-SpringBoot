package org.example.dto.requests;

import jakarta.validation.constraints.*;
import org.example.dto.ValidationPatterns;
import org.example.exceptions.InvalidCredentialsException;

public class CustomerUpdateRequest {

    @NotNull(message = InvalidCredentialsException.INVALID_CREDENTIALS_MSG)
    @Min(value = 10000, message = InvalidCredentialsException.INVALID_CREDENTIALS_MSG)
    private Long customerId;

    @Pattern(regexp = ValidationPatterns.NAME_REGEX, message = ValidationPatterns.INVALID_NAME_FORMAT_MESSAGE)
    private String name;

    @Pattern(regexp = ValidationPatterns.CNPJ_REGEX, message = ValidationPatterns.INVALID_CNPJ_FORMAT_MESSAGE)
    private String cnpj;

    @Pattern(regexp = ValidationPatterns.EMAIL_REGEX, message = ValidationPatterns.INVALID_EMAIL_FORMAT_MESSAGE)
    private String email;

    @Pattern(regexp = ValidationPatterns.PHONE_REGEX, message = ValidationPatterns.INVALID_PHONE_FORMAT_MESSAGE)
    private String phone;

    @NotBlank(message = InvalidCredentialsException.INVALID_CREDENTIALS_MSG)
    @Size(min = 8, max = 72, message = InvalidCredentialsException.INVALID_CREDENTIALS_MSG)
    private String password;

    @Size(min = 8, max = 72, message = ValidationPatterns.INVALID_NEW_PASSWORD_FORMAT_MESSAGE)
    @Pattern(regexp = ValidationPatterns.PASSWORD_REGEX, message = ValidationPatterns.INVALID_NEW_PASSWORD_FORMAT_MESSAGE)
    private String updatePassword;

    protected CustomerUpdateRequest() {}

    @AssertTrue(message = "Error: Exactly one field must be provided for update.")
    public boolean isSingleUpdatableFieldProvided() {
        int count = 0;
        if (name != null && !name.isBlank()) count++;
        if (cnpj != null && !cnpj.isBlank()) count++;
        if (email != null && !email.isBlank()) count++;
        if (phone != null && !phone.isBlank()) count++;
        if (updatePassword != null && !updatePassword.isBlank()) count++;
        return count == 1;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long newCustomerId) {
        this.customerId = newCustomerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String newName) {
        this.name = newName;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String newCnpj) {
        this.cnpj = newCnpj;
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String newPassword) {
        this.password = newPassword;
    }

    public String getUpdatePassword() {
        return updatePassword;
    }

    public void setUpdatePassword(String newUpdatePassword) {
        this.updatePassword = newUpdatePassword;
    }
}
