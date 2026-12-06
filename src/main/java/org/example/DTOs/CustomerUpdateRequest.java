package org.example.DTOs;

public class CustomerUpdateRequest {

    private Long customerId;
    private String name;
    private String cnpj;
    private String email;
    private String phone;
    private String password;
    private String updatePassword;

    protected CustomerUpdateRequest() {}

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long newCustomerId) {
        this.customerId = newCustomerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String newName) {
        this.name = newName;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String newCnpj) {
        this.cnpj = newCnpj;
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

    public String getUpdatePassword() {
        return updatePassword;
    }

    public void setUpdatePassword(String newUpdatePassword) {
        this.updatePassword = newUpdatePassword;
    }
}
