package org.example.dto.responses;

import org.example.enums.CustomerType;

import java.time.LocalDateTime;

public class CustomerLoginResponse {

    private Long customerId;
    private CustomerType type;
    private String cpf;
    private String cnpj;
    private String name;
    private String email;
    private String phone;
    private LocalDateTime createdAt;

    protected CustomerLoginResponse() {}

    public CustomerLoginResponse(Long customerId, CustomerType type, String name, String email, String phone,
                                 LocalDateTime createdAt) {
        this.customerId = customerId;
        this.type = type;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.createdAt = createdAt;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long newCustomerId) {
        this.customerId = newCustomerId;
    }

    public CustomerType getType() {
        return type;
    }

    public void setType(CustomerType newType) {
        this.type = newType;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String newCpf) {
        this.cpf = newCpf;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String newCnpj) {
        this.cnpj = newCnpj;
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

