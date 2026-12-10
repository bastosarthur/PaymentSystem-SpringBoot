package org.example.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.example.dto.ValidationPatterns;

public class MerchantLoginRequest {

    public static final String WRONG_CREDENTIALS_MSG = "Wrong credentials. Please try again.";

    @NotBlank(message = WRONG_CREDENTIALS_MSG)
    @Pattern(regexp = ValidationPatterns.EMAIL_REGEX, message = WRONG_CREDENTIALS_MSG)
    private String email;

    @NotBlank(message = WRONG_CREDENTIALS_MSG)
    @Size(min = 8, max = 72, message = WRONG_CREDENTIALS_MSG)
    private String password;

    protected MerchantLoginRequest() {}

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
