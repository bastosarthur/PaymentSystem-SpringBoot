package org.example.Services;

import org.example.DAOs.*;
import org.example.DTOs.*;
import org.example.Entities.*;
import org.example.Exceptions.*;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import org.example.*;
import org.mindrot.jbcrypt.BCrypt;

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

    public void registerCustomer(CustomerRegistRequest request) {
        if (request == null ||
                request.getCustomerId() == null || request.getCustomerId().isBlank() ||
                request.getType() == null || request.getType().isBlank() ||
                request.getName() == null || request.getName().isBlank() ||
                request.getEmail() == null || request.getEmail().isBlank() ||
                request.getPhone() == null || request.getPhone().isBlank()) {
            throw new BadRequestException("All fields are required for registration");
        }

        if (!request.getType().equalsIgnoreCase("PERSON") &&
                !request.getType().equalsIgnoreCase("BUSINESS")) {
            throw new BadRequestException("Invalid customer type. Must be PERSON or BUSINESS");
        }

        if (request.getType().equalsIgnoreCase("PERSON") &&
                !request.getCustomerId().matches("^\\d{11}$")) {
            throw new BadRequestException("Invalid CPF format. Must have 11 digits.");
        }
        if (request.getType().equalsIgnoreCase("BUSINESS") &&
                !request.getCustomerId().matches("^\\d{14}$")) {
            throw new BadRequestException("Invalid CNPJ format. Must have 14 digits.");
        }
        if (!request.getPassword().matches("^(?=.*[A-Z])\\\\S{8,72}$")) {
            throw new BadRequestException("Invalid password format."); // 8+ digits letter or numbers, no space
                                                        // at least 1 UPPERCASE letter, special symbols allowed
                                                        // but not required
        }
        if (!request.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new BadRequestException("Invalid email format.");
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Customer tryCustomer = session.find(Customer.class, request.getCustomerId());
            if (tryCustomer != null) {
                throw new ResourceAlreadyRegisteredException("Error. Customer already registered.");
            }
            Transaction transaction = session.beginTransaction();
            Customer newCustomer = new Customer(
                    request.getCustomerId(), request.getType(), request.getName(), request.getEmail(), request.getPhone());
            String hashedPassword = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt());
            CustomerCredentials credentials = new CustomerCredentials(request.getCustomerId(), hashedPassword);
            try {
                customerDAO.persistCustomer(session, newCustomer);
                session.flush();
                customerDAO.persistCustomerCredentials(session, credentials);
                transaction.commit();
            } catch (org.hibernate.exception.ConstraintViolationException exception) {
                String constraintName = exception.getConstraintName();
                if (constraintName != null) {
                    if (exception.getConstraintName().contains("unique_customer_email")) {
                        if (transaction.isActive()) {
                            transaction.rollback();
                        }
                        throw new ResourceAlreadyRegisteredException("Error. Email already registered.");
                    }
                    if (exception.getConstraintName().contains("unique_customer_phone")) {
                        if (transaction.isActive()) {
                            transaction.rollback();
                        }
                        throw new ResourceAlreadyRegisteredException("Error. Phone already registered.");
                    }
                }
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    public CustomerResponse customerLogin(CustomerLoginRequest request) {
        if (request == null || request.getId() == null || request.getId().isBlank() ||
                request.getPassword() == null || request.getPassword().isBlank()) {
            throw new BadRequestException("Wrong credentials. Please try again.");
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            CustomerCredentials tryCustomer = customerDAO.customerLogin(session, request.getId());
            if (tryCustomer == null || !BCrypt.checkpw(request.getPassword(), tryCustomer.getPassword())) {
                throw new BadRequestException("Wrong credentials. Please try again.");
            }

            Customer customer = session.find(Customer.class, request.getId());
            return new CustomerResponse(customer.getId(), customer.getType(),
                    customer.getName(), customer.getEmail(), customer.getPhone(), customer.getCreatedAt());
        }
    }
}
