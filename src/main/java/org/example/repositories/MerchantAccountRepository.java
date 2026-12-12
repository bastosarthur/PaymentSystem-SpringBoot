package org.example.repositories;

import jakarta.persistence.LockModeType;
import org.example.entities.MerchantAccount;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;


@Repository
public interface MerchantAccountRepository extends JpaRepository<MerchantAccount, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m from MerchantAccount m WHERE m.merchantId = :merchantId")
    Optional<MerchantAccount> findByIdForUpdate(@Param("merchantId") Long merchantId);

}
