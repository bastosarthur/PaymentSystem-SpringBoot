package org.example.DTOs;

public class MerchantRegistRequest {

    private String cnpj;
    private String name;
    private String email;
    private String phone;
    private String accNumber;
    private String password;

    protected MerchantRegistRequest() {}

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

    public String getAccNumber() {
        return accNumber;
    }

    public void setAccNumber(String newAccNumber) {
        this.accNumber = newAccNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String newPassword) {
        this.password = newPassword;
    }
}
