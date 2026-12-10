package org.example.repositories;

import org.example.entities.CustomerCredentials;
import org.hibernate.Session;
import org.example.entities.Customer;
import jakarta.annotation.PostConstruct;

import org.springframework.stereotype.Repository;

@Repository
public class CustomerDAO {

    @PostConstruct
    public void initialize() {
        System.out.println("CustomerDAO has been initialized successfully");
    }

    public void persistCustomer(Session session, Customer customer) {
        session.persist(customer);
    }

    public Customer findCustomer(Session session, Long id) {
        return session.find(Customer.class, id);
    }

    public Customer findCustomerByCpf(Session session, String cpf) {
        return session.createNativeQuery("""
                    SELECT *
                    FROM payment_system.customers c
                    WHERE c.cpf = :cpf
                    """, Customer.class)
                .setParameter("cpf", cpf)
                .uniqueResult();
    }

    public Customer findCustomerByCnpj(Session session, String cnpj) {
        return session.createNativeQuery("""
                    SELECT *
                    FROM payment_system.customers c
                    WHERE c.cpf = :cnpj
                    """, Customer.class)
                .setParameter("cpf", cnpj)
                .uniqueResult();
    }

    public Customer findCustomerByEmail(Session session, String email) {
        return session.createQuery("""
                    FROM Customer
                    WHERE email = :email
                    """, Customer.class)
                .setParameter("email", email)
                .uniqueResult();
    }

    public void persistCustomerCredentials(Session session, CustomerCredentials request) {
        session.persist(request);
    }

    public CustomerCredentials customerLogin(Session session, Long customerId) {
        return session.find(CustomerCredentials.class, customerId);
    }
}
