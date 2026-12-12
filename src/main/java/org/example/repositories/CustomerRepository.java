package org.example.repositories;

import org.example.entities.Customer;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByEmailIgnoreCase(String email);
    boolean existsByPhone(String phone);
    boolean existsByCpf(String cpf);
    boolean existsByCnpj(String cnpj);

    Optional<Customer> findByEmailIgnoreCase(String email);
}
