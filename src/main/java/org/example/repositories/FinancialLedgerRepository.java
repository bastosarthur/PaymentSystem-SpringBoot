package org.example.repositories;

import org.example.entities.FinancialLedger;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface FinancialLedgerRepository extends JpaRepository<FinancialLedger, Long> {

}
