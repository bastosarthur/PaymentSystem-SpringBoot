package org.example.DAOs;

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
}
