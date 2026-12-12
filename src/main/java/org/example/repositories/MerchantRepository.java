package org.example.repositories;

import org.example.entities.Merchant;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

@Repository
public interface MerchantRepository extends JpaRepository<Merchant, Long> {

    boolean existsByCnpj(String cnpj);
    boolean existsByPhone(String phone);
    boolean existsByAccountNumber(String accountNumber);
    boolean existsByNameIgnoreCase(String name);
    boolean existsByEmailIgnoreCase(String email);

    Optional<Merchant> findByEmailIgnoreCase(String email);
}
