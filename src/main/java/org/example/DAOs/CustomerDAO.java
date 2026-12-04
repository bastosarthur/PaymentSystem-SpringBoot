package org.example.DAOs;

import org.example.Entities.CustomerCredentials;
import org.hibernate.Session;
import org.example.Entities.Customer;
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

    public Customer findCustomer(Session session, String id) {
        return session.find(Customer.class, id);
    }

    public void persistCustomerCredentials(Session session, CustomerCredentials request) {
        session.persist(request);
    }

    public CustomerCredentials customerLogin(Session session, String customerId) {
        return session.find(CustomerCredentials.class, customerId);
    }
}
