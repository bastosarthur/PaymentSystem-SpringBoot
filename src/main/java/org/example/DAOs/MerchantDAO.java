package org.example.DAOs;

import org.example.Entities.Merchant;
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

    public Merchant findMerchant(Session session, String cnpj) {
        return session.find(Merchant.class, cnpj);
    }

    public void deleteMerchant(Session session, Merchant merchant) {
        session.remove(merchant);
    }
}
