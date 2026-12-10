package org.example.repositories;

import org.example.entities.Withdrawn;
import org.hibernate.Session;
import org.springframework.stereotype.Repository;
import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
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

    public List<Withdrawn> allMerchantWithdraws(Session session, String cnpj) {
        return session.createQuery("""
                    FROM Withdrawn
                    WHERE merchant.cnpj = :cnpj
                    ORDER BY withdrawnId DESC
                    """, Withdrawn.class)
                .setParameter("cnpj", cnpj)
                .getResultList();
    }

    public List<Withdrawn> merchantWithdrawsByStatus(Session session, String cnpj, String status) {
        return session.createQuery("""
                    FROM Withdrawn
                    WHERE merchant.cnpj = :cnpj
                    AND status = :status
                    ORDER BY withdrawnId DESC
                    """, Withdrawn.class)
                .setParameter("cnpj", cnpj)
                .setParameter("status", status)
                .getResultList();
    }

    public List<Withdrawn> merchantWithdrawsByDate(Session session, String cnpj, LocalDate date) {
        return session.createQuery("""
                    FROM Withdrawn
                    WHERE merchant.cnpj = :cnpj
                    AND DATE(createdAt) = :date
                    ORDER BY createdAt DESC
                    """, Withdrawn.class)
                .setParameter("cnpj", cnpj)
                .setParameter("date", date)
                .getResultList();
    }

    public BigDecimal avgMerchantWithdrawnByStatus(Session session, String cnpj, String status) {
        return session.createQuery("""
                    SELECT AVG(amount)
                    FROM Withdrawn
                    WHERE status = :status
                    AND merchant.cnpj = :cnpj
                    """, BigDecimal.class)
                .setParameter("status", status)
                .setParameter("cnpj", cnpj)
                .getSingleResultOrNull();
    }

    public BigDecimal sumMerchantWithdrawnByStatus(Session session, String cnpj, String status) {
        return session.createQuery("""
                    SELECT SUM(amount)
                    FROM Withdrawn
                    WHERE status = :status
                    AND merchant.cnpj = :cnpj
                    """, BigDecimal.class)
                .setParameter("status", status)
                .setParameter("cnpj", cnpj)
                .getSingleResultOrNull();
    }

    public BigDecimal sumAllWithdrawalsByStatus(Session session, String status) {
        return session.createQuery("""
                    SELECT SUM(amount)
                    FROM Withdrawn
                    WHERE status = :status
                    """, BigDecimal.class)
                .setParameter("status", status)
                .getSingleResultOrNull();
    }




}
