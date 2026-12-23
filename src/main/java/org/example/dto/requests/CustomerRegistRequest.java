package org.example.dto.requests;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.example.dto.ValidationPatterns;
import org.example.enums.CustomerType;

public class CustomerRegistRequest {

    @Pattern(regexp = ValidationPatterns.CPF_REGEX, message = ValidationPatterns.INVALID_CPF_FORMAT_MESSAGE)
    private String cpf;

    @Pattern(regexp = ValidationPatterns.CNPJ_REGEX, message = ValidationPatterns.INVALID_CNPJ_FORMAT_MESSAGE)
    private String cnpj;

    @NotBlank(message = "Customer type is required.")
    @Pattern(regexp = "^(?i)(PERSON|BUSINESS)$", message = "Invalid customer type. Must be PERSON or BUSINESS")
    private CustomerType type;

    @NotBlank(message = "Name is required.")
    @Pattern(regexp = ValidationPatterns.NAME_REGEX, message = ValidationPatterns.INVALID_NAME_FORMAT_MESSAGE)
    private String name;

    @NotBlank(message = "Email is required")
    @Pattern(regexp = ValidationPatterns.EMAIL_REGEX, message = ValidationPatterns.INVALID_EMAIL_FORMAT_MESSAGE)
    private String email;

    @NotBlank(message = "Phone is required.")
    @Pattern(regexp = ValidationPatterns.PHONE_REGEX, message = ValidationPatterns.INVALID_PHONE_FORMAT_MESSAGE)
    private String phone;

    @NotBlank(message = "Password is required.")
    @Pattern(regexp = ValidationPatterns.PASSWORD_REGEX, message = ValidationPatterns.INVALID_NEW_PASSWORD_FORMAT_MESSAGE)
    private String password;

    protected CustomerRegistRequest() {}

    // Cross-field validation: Hibernate Validator automatically runs any boolean method
    // starting with "is" (or "get") that is annotated with @AssertTrue.
    @AssertTrue(message = "CPF is required for PERSON and CNPJ is required for BUSINESS.")
    public boolean isDocumentValidForType() {
        if (type == null) {
            return true; // Let @NotBlank on 'type' report the missing type instead of duplicating errors
        }
        if (type.equals(CustomerType.PERSON)) {
            return cpf != null && !cpf.isBlank();
        }
        if (type.equals(CustomerType.BUSINESS)) {
            return cnpj != null && !cnpj.isBlank();
        }
        return true; // Let @Pattern on 'type' report invalid values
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

    public CustomerType getType() {
        return type;
    }

    public void setType(CustomerType newType) {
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
