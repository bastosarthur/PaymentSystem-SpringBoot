package org.example.Entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

@Entity
@Table(name = "merchant_credentials", schema = "payment_system")
public class MerchantCredentials {

    @Id
    @Column(name = "merchant_id", updatable = false, length = 14)
    private Long merchantId;

    @Column(name = "merchant_password", nullable = false, length = 60)
    private String password;

    @Generated(event = EventType.INSERT)
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    protected MerchantCredentials() {}

    public MerchantCredentials(Long merchantId, String password) {
        this.merchantId = merchantId;
        this.password = password;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(Long newMerchantId) {
        this.merchantId = newMerchantId;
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
