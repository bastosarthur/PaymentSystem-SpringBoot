package org.example.repositories;

import org.example.entities.Merchant;
import org.example.entities.MerchantAccount;
import org.example.entities.MerchantCredentials;
import org.springframework.stereotype.Repository;
import jakarta.annotation.PostConstruct;

import org.hibernate.Session;

@Repository
public class MerchantDAO {

    @PostConstruct
    public void initialize() {
        System.out.println("MerchantDAO has been initialized successfully");
    }

    public void persistMerchant(Session session, Merchant merchant) {
        session.persist(merchant);
    }

    public void persistMerchantCredentials(Session session, MerchantCredentials credentials) {
        session.persist(credentials);
    }

    public void persistMerchantAccount(Session session, MerchantAccount account) {
        session.persist(account);
    }

    public Merchant findMerchant(Session session, Long merchantId) {
        return session.find(Merchant.class, merchantId);
    }

    public Merchant findMerchantByEmail(Session session, String email) {
        return session.createQuery("""
                        FROM Merchant
                        WHERE email = :email
                        """, Merchant.class)
                .setParameter("email", email)
                .uniqueResult();
    }

    public Merchant findMerchantByCnpj(Session session, String cnpj) {
        return session.createQuery("""
                        FROM Merchant
                        WHERE cnpj = :cnpj
                        """, Merchant.class)
                .setParameter("cnpj", cnpj)
                .uniqueResult();
    }

    public void deleteMerchant(Session session, Merchant merchant) {
        session.remove(merchant);
    }

    public MerchantCredentials merchantLogin(Session session, Long merchantId) {
        return session.createQuery("""
                        FROM MerchantCredentials
                        WHERE merchantId = :merchantId
                        """, MerchantCredentials.class)
                .setParameter("merchantId", merchantId)
                .uniqueResult();
    }
}
