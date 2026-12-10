package org.example.DTOs;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CustomerLoginRequest {

    @Min(value = 10000, message = "Wrong credentials. Please try again.")
    private Long customerId;

    @Pattern(regexp = ValidationPatterns.EMAIL_REGEX, message = "Wrong credentials. Please try again.")
    private String email;

    @NotBlank(message = "Wrong credentials. Please try again.")
    @Size(min = 8, max = 72, message = "Wrong credentials. Please try again.")
    private String password;

    protected CustomerLoginRequest() {}

    @AssertTrue
    public boolean isIdentifierProvided() {
        boolean hasId = customerId != null;
        boolean hasEmail = email != null && !email.isBlank();
        return hasId || hasEmail;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long newCustomerId) {
        this.customerId = newCustomerId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String newEmail) {
        this.email = newEmail;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String newPassword) {
        this.password = newPassword;
    }
}
