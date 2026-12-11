package org.example.repositories;

import org.example.entities.Withdrawn;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface WithdrawnRepository extends JpaRepository<Withdrawn, Long> {

    @Query("""
            SELECT w
            FROM Withdrawn w
            WHERE w.merchant.cnpj = :cnpj
            ORDER BY w.withdrawnId
            """)
    List<Withdrawn> allMerchantWithdraws(@Param("cnpj") String cnpj);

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
