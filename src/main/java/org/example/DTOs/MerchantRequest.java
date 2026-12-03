package org.example.DTOs;

public class MerchantRequest {

    private String cnpj;
    private String name;
    private String email;
    private String phone;
    private String accNumber;

    protected MerchantRequest() {}

    public String getCnpj() {
        return cnpj;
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

    public String getAccNumber() {
        return accNumber;
    }
}
