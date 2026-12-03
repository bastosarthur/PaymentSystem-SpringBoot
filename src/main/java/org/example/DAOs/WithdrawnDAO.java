package org.example.DAOs;

import org.example.Entities.Withdrawn;
import org.hibernate.Session;
import org.springframework.stereotype.Repository;
import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.List;

public class WithdrawnDAO {

    @PostConstruct
    public void initialize() {
        System.out.println("WithdrawnDAO has been initialized successfully");
    }

    public void persistWithdrawn(Session session, Withdrawn request) {
        session.persist(request);
    }

    public Withdrawn findWithdrawn(Session session, int withdrawnId) {
        return session.find(Withdrawn.class, withdrawnId);
    }

    public List<Withdrawn> allMerchantWithdrawns(Session session, String cnpj) {
        return session.createQuery("""
                    FROM Withdrawn
                    WHERE merchant.cnpj = :cnpj
                    """, Withdrawn.class)
                .setParameter("cnpj", cnpj)
                .getResultList();
    }
}
