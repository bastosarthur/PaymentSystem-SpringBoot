package org.example.Entities;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "merchant_acc_balance", schema = "payment_system")
public class MerchantAccount {

    @Id
    @JoinColumn(name = "cnpj", nullable = false, updatable = false)
    private Merchant merchant;

    @Column(name = "available_balance", nullable = false)
    private BigDecimal availableBalance;

    @Column(name = "pending_balance", nullable = false)
    private BigDecimal pendingBalance;

    public Merchant getMerchant() {
        return merchant;
    }

    public void setMerchant(Merchant newMerchant) {
        this.merchant = newMerchant;
    }

    public BigDecimal getAvailableBalance() {
        return availableBalance;
    }

    public void setAvailableBalance(BigDecimal newBalance) {
        this.availableBalance = newBalance;
    }

    public BigDecimal getPendingBalance() {
        return pendingBalance;
    }

    public void setPendingBalance(BigDecimal newPendingBalance) {
        this.pendingBalance = newPendingBalance;
    }
}
