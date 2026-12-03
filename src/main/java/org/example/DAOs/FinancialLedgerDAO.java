package org.example.DAOs;

import org.example.Entities.FinancialLedger;
import org.springframework.stereotype.Repository;
import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import org.hibernate.Session;

@Repository
public class FinancialLedgerDAO {

    @PostConstruct
    public void initialize() {
        System.out.println("FinancialLedgerDAO has been initialied successfully");
    }

    public void persistFinanceTransaction(Session session, FinancialLedger transaction) {
        session.persist(transaction);
    }

    public FinancialLedger findFinanceTransaction(Session session, int transactionId) {
        return session.find(FinancialLedger.class, transactionId);
    }
}
