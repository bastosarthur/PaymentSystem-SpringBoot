package org.example.repositories;

import org.example.entities.MerchantCredentials;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface MerchantCredentialsRepository extends JpaRepository<MerchantCredentials, Long> {

}
