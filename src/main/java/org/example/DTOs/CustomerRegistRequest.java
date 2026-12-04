package org.example.DTOs;

public class CustomerRegistRequest {

    private String customerId;
    private String type;
    private String name;
    private String email;
    private String phone;
    private String password;

    protected CustomerRegistRequest() {}

    public String getId() {
        return customerId;
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getPassword() {
        return password;
    }


}
