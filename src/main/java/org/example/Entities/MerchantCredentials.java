package org.example.Entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

@Entity
@Table(name = "merchant_credentials", schema = "payment_system")
public class MerchantCredentials {

    @Id
    @Column(name = "merchant_cnpj", updatable = false, insertable = false, length = 14)
    private String merchantCnpj;

    @Column(name = "merchant_password", nullable = false, length = 60)
    private String password;

    @Generated(event = EventType.INSERT)
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    protected MerchantCredentials() {}

    public MerchantCredentials(String merchantCnpj, String password) {
        this.merchantCnpj = merchantCnpj;
        this.password = password;
        this.updatedAt = LocalDateTime.now();
    }

    public String getMerchantCnpj() {
        return merchantCnpj;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String newPassword) {
        this.password = newPassword;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt() {
        this.updatedAt = LocalDateTime.now();
    }
}
