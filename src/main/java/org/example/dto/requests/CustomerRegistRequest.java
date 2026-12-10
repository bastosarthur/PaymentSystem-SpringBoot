package org.example.dto.requests;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.example.dto.ValidationPatterns;

public class CustomerRegistRequest {

    @Pattern(regexp = ValidationPatterns.CPF_REGEX, message = "Invalid CPF format." +
            " Must have 11 digits without punctuation.")
    private String cpf;

    @Pattern(regexp = ValidationPatterns.CNPJ_REGEX, message = "Invalid CNPJ format. " +
            "Must have 14 digits without punctuation.")
    private String cnpj;

    @NotBlank(message = "Customer type is required.")
    @Pattern(regexp = "^(?i)(PERSON|BUSINESS)$", message = "Invalid customer type. Must be PERSON or BUSINESS")
    private String type;

    @NotBlank(message = "Name is required.")
    @Pattern(regexp = ValidationPatterns.NAME_REGEX, message = "Invalid name format.")
    private String name;

    @NotBlank(message = "Email is required")
    @Pattern(regexp = ValidationPatterns.EMAIL_REGEX, message = "Invalid email format")
    private String email;

    @NotBlank(message = "Phone is required.")
    @Pattern(regexp = ValidationPatterns.PHONE_REGEX, message = "Invalid phone format.")
    private String phone;

    @NotBlank(message = "Password is required.")
    @Pattern(regexp = ValidationPatterns.PASSWORD_REGEX, message = "Invalid password format")
    private String password;

    protected CustomerRegistRequest() {}

    // Cross-field validation: Hibernate Validator automatically runs any boolean method
    // starting with "is" (or "get") that is annotated with @AssertTrue.
    @AssertTrue(message = "CPF is required for PERSON and CNPJ is required for BUSINESS.")
    public boolean isDocumentValidForType() {
        if (type == null || type.isBlank()) {
            return true; // Let @NotBlank on 'type' report the missing type instead of duplicating errors
        }
        if (type.equalsIgnoreCase("PERSON")) {
            return cpf != null && !cpf.isBlank();
        }
        if (type.equalsIgnoreCase("BUSINESS")) {
            return cnpj != null && !cpf.isBlank();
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
