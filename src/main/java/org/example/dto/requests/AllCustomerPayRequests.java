package org.example.dto.requests;

public class AllCustomerPayRequests {

    private Long customerId;
    private String password;

    protected AllCustomerPayRequests() {}

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long newCustomerId) {
        this.customerId = newCustomerId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String newPassword) {
        this.password = newPassword;
    }
}
