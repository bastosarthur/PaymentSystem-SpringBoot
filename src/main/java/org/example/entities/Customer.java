package org.example.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

import org.example.enums.CustomerType;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

@Entity
@Table(name = "customers", schema = "payment_system")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id", updatable = false)
    private Long customerId;

    @Column(name = "type", nullable = false, updatable = false)
    private CustomerType type;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "phone", nullable = false, unique = true, length = 11)
    private String phone;

    @Generated(event = EventType.INSERT)
    @Column(name = "created_at", updatable = false, nullable = false, insertable = false)
    private LocalDateTime createdAt;

    @Column(name = "cpf", updatable = false, length = 11, unique = true)
    private String cpf;

    @Column(name = "cnpj", length = 14, unique = true)
    private String cnpj;

    protected Customer() {}

    public Customer(CustomerType type, String name, String email, String phone) {
        this.type = type;
        this.name = name;
        this.email = email;
        this.phone = phone;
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

    public Long getCustomerId() {
        return customerId;
    }

    public void setId(Long newId) {
        this.customerId = newId;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
