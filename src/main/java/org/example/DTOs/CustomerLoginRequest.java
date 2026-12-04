package org.example.DTOs;

public class CustomerLoginRequest {

    private String id;
    private String password;

    protected CustomerLoginRequest() {}

    public String getId() {
        return id;
    }

    public String getPassword() {
        return password;
    }
}
