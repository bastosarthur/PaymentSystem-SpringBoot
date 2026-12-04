package org.example.Entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

@Entity
@Table(name = "customers_credentials", schema = "payment_system")
public class CustomerCredentials {

    @Id
    @Column(name = "customer_id", updatable = false, length = 14)
    private String customerId;

    @Column(name = "customer_password", nullable = false, length = 60)
    private String password;

    @Generated(event = EventType.INSERT)
    @Column(name = "updated_at", insertable = false, nullable = false)
    private LocalDateTime updatedAt;

    protected CustomerCredentials() {}

    public CustomerCredentials(String customerId, String password) {
        this.customerId = customerId;
        this.password = password;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String newCustomerId) {
        this.customerId = newCustomerId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String newPassword) {
        this.password = password;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime newUpdatedAt) {
        this.updatedAt = newUpdatedAt;
    }
}
