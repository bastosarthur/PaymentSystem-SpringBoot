package org.example.DTOs;

import java.time.LocalDateTime;

public class CustomerResponse {

    private String id;
    private String type;
    private String name;
    private String email;
    private String phone;
    private LocalDateTime createdAt;

    protected CustomerResponse() {}

    public CustomerResponse(String id, String type, String name, String email, String phone,
                            LocalDateTime createdAt) {
        this.id = id;
        this.type = type.toUpperCase();
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String newId) {
        this.id = newId;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

}

