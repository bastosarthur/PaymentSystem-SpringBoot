package org.example.repositories;

import org.example.entities.MerchantAccount;
import org.hibernate.Session;
import org.springframework.stereotype.Repository;
import jakarta.annotation.PostConstruct;

@Repository
public class MerchantAccDAO {

    @PostConstruct
    public void initialize() {
        System.out.println("MerchantAccDAO has been initialized successfully");
    }

    public void persistMerchantAccount(Session session, MerchantAccount account) {
        session.persist(account);
    }

    public MerchantAccount findMerchantAccount(Session session, String cnpj) {
        return session.find(MerchantAccount.class, cnpj);
    }
}
