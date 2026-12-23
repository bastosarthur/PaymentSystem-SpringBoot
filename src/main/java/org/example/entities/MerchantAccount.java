package org.example.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "merchant_acc_balance", schema = "payment_system")
public class MerchantAccount {

    @Id
    @Column(name = "merchant_id", nullable = false)
    private Long merchantId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "merchant_id")
    private Merchant merchant;

    @Column(name = "available_balance", nullable = false)
    private BigDecimal availableBalance;

    @Column(name = "pending_balance", nullable = false)
    private BigDecimal pendingBalance;

    @Column(name = "blocked_balance", nullable = false)
    private BigDecimal blockedBalance;

    protected MerchantAccount() {}

    public MerchantAccount(Merchant merchant) {
        this.merchant = merchant;
        this.availableBalance = BigDecimal.ZERO;
        this.pendingBalance = BigDecimal.ZERO;
    }

    public Long getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(Long newMerchantId) {
        this.merchantId = newMerchantId;
    }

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

    public BigDecimal getBlockedBalance() {
        return blockedBalance;
    }

    public void setBlockedBalance(BigDecimal newBlockedBalance) {
        this.blockedBalance = newBlockedBalance;
    }
}
