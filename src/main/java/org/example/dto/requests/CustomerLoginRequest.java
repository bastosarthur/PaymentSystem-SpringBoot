package org.example.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.example.dto.ValidationPatterns;
import org.example.exceptions.ErrorMessages;
import org.example.exceptions.InvalidCredentialsException;

public class CustomerLoginRequest {

    @NotBlank(message = InvalidCredentialsException.INVALID_CREDENTIALS_MSG)
    @Pattern(regexp = ValidationPatterns.EMAIL_REGEX, message = InvalidCredentialsException.INVALID_CREDENTIALS_MSG)
    private String email;

    @NotBlank(message = InvalidCredentialsException.INVALID_CREDENTIALS_MSG)
    @Size(min = 8, max = 72, message = InvalidCredentialsException.INVALID_CREDENTIALS_MSG)
    private String password;

    protected CustomerLoginRequest() {}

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
