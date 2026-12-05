package org.example.DTOs;

public class MerchantLoginRequest {

    private String email;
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
