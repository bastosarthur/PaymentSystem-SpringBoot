package org.example.Services;

import org.example.DAOs.*;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import org.example.*;

@Service
public class CustomerService {

    private final CustomerDAO customerDAO;

    public CustomerService(CustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("CustomerService has been initialized successfully");
    }


}
