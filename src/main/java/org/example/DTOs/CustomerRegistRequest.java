package org.example.DTOs;

public class CustomerRegistRequest {

    private String customerId;
    private String type;
    private String name;
    private String email;
    private String phone;
    private String password;

    protected CustomerRegistRequest() {}

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String newCustomerId) {
        this.customerId = newCustomerId;
    }

    public String getType() {
        return type;
    }

    public void setType(String newType) {
        this.type = newType;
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String newPassword) {
        this.password = newPassword;
    }


}
