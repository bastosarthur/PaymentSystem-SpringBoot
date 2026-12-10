package org.example.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CustomerLoginRequest {

    @NotBlank(message = "Wrong credentials. Please try again.")
    @Pattern(regexp = ValidationPatterns.EMAIL_REGEX, message = "Wrong credentials. Please try again.")
    private String email;

    @NotBlank(message = "Wrong credentials. Please try again.")
    @Size(min = 8, max = 72, message = "Wrong credentials. Please try again.")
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
