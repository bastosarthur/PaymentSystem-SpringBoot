package org.example.dto.requests;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.example.dto.ValidationPatterns;

public class MerchantRegistRequest {

    @NotBlank(message = "CNPJ required.")
    @Pattern(regexp = ValidationPatterns.CNPJ_REGEX, message = ValidationPatterns.INVALID_CNPJ_FORMAT_MESSAGE)
    private String cnpj;

    @NotBlank(message = "Company name required.")
    @Pattern(regexp = ValidationPatterns.NAME_REGEX, message = ValidationPatterns.INVALID_BUSINESS_NAME_FORMAT_MESSAGE)
    private String name;

    @NotBlank(message = "Email required.")
    @Pattern(regexp = ValidationPatterns.EMAIL_REGEX, message = ValidationPatterns.INVALID_EMAIL_FORMAT_MESSAGE)
    private String email;

    @NotBlank(message = "Phone required.")
    @Pattern(regexp = ValidationPatterns.PHONE_REGEX, message = ValidationPatterns.INVALID_PHONE_FORMAT_MESSAGE)
    private String phone;

    @NotBlank(message = "Bank account number required.")
    @Pattern(regexp = ValidationPatterns.ACC_NUMBER_REGEX, message = ValidationPatterns.INVALID_ACCOUNT_FORMAT_MESSAGE)
    private String accNumber;

    @NotBlank(message = "Password required.")
    @Pattern(regexp = ValidationPatterns.PASSWORD_REGEX, message = ValidationPatterns.INVALID_NEW_PASSWORD_FORMAT_MESSAGE)
    private String password;

    protected MerchantRegistRequest() {}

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

    public String getAccNumber() {
        return accNumber;
    }

    public void setAccNumber(String newAccNumber) {
        this.accNumber = newAccNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String newPassword) {
        this.password = newPassword;
    }
}
