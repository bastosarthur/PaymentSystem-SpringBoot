package org.example.services;

import org.example.repositories.*;
import org.example.dto.requests.CustomerLoginRequest;
import org.example.dto.requests.CustomerRegistRequest;
import org.example.dto.requests.CustomerUpdateRequest;
import org.example.dto.responses.CustomerLoginResponse;
import org.example.entities.*;
import org.example.exceptions.*;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import org.example.*;
import org.mindrot.jbcrypt.BCrypt;

@Service
public class CustomerService {

    private final CustomerRepository customerDAO;
    private static final String nameRegex =
            "^[\\p{Lu}][\\p{Ll}]*(?:['-][\\p{Lu}]" +
                    "[\\p{Ll}]*)*(?: (?:da|de|do|das|dos|e|[\\p{Lu}][\\p{Ll}]*(?:['-][\\p{Lu}][\\p{Ll}]*)*))*$";
    private static final String cnpjRegex = "^\\d{14}$";
    private static final String emailRegex = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
    private static final String passwordRegex = "^(?=.*[A-Z])\\S{8,72}$";
    private static final String cpfRegex = "^\\d{11}$";
    private static final String phoneRegex = "^[1-9]{2}9[0-9]{8}$";
    private static final String INVALID_CREDENTIALS_MSG = "Wrong credentials. Please try again.";

    public CustomerService(CustomerRepository customerDAO) {
        this.customerDAO = customerDAO;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("CustomerService has been initialized successfully");
    }

    public void registerCustomer(CustomerRegistRequest request) {
        String type = request.getType().toUpperCase();
        Customer newCustomer = new Customer(type, request.getName(), request.getEmail(), request.getPhone());

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            if (type.equals("PERSON")) {
                if (customerDAO.findCustomerByCpf(session, request.getCpf()) != null) {
                    throw new ResourceAlreadyRegisteredException("Error. Cpf already registered.");
                }
                newCustomer.setCpf(request.getCpf());
            } else if (type.equals("BUSINESS")) {
                if (customerDAO.findCustomerByCnpj(session, request.getCnpj()) != null) {
                    throw new ResourceAlreadyRegisteredException("Error. CNPJ already registered.");
                }
                newCustomer.setCnpj(request.getCnpj());
            }
            Transaction transaction = session.beginTransaction();
            try {
                customerDAO.persistCustomer(session, newCustomer);
                session.flush();
                String hashedPassword = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt());
                CustomerCredentials credentials = new CustomerCredentials(newCustomer.getCustomerId(), hashedPassword);
                customerDAO.persistCustomerCredentials(session, credentials);
                transaction.commit();
            } catch (org.hibernate.exception.ConstraintViolationException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                String constraintName = exception.getConstraintName();
                if (constraintName != null) {
                    if (exception.getConstraintName().contains("unique_customer_email")) {
                        throw new ResourceAlreadyRegisteredException("Error. Email already registered.");
                    }
                    if (exception.getConstraintName().contains("unique_customer_phone")) {
                        throw new ResourceAlreadyRegisteredException("Error. Phone already registered.");
                    }
                    if (exception.getConstraintName().contains("unique_customer_cpf")) {
                        throw new ResourceAlreadyRegisteredException("Error. CPF already registered.");
                    }
                    if (exception.getConstraintName().contains("unique_customer_cnpj")) {
                        throw new ResourceAlreadyRegisteredException("Error. CNPJ already registered.");
                    }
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

    public CustomerLoginResponse customerLogin(CustomerLoginRequest request) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Customer tryCustomer = customerDAO.findCustomerByEmail(session, request.getEmail());
            if (tryCustomer == null) {
                throw new BadRequestException(CustomerLoginRequest.WRONG_CREDENTIALS_MSG);
            }
            CustomerCredentials credentials = customerDAO.customerLogin(session, tryCustomer.getCustomerId());
            if (credentials == null || !BCrypt.checkpw(request.getPassword(), credentials.getPassword())) {
                throw new BadRequestException(CustomerLoginRequest.WRONG_CREDENTIALS_MSG);
            }

            CustomerLoginResponse response = new CustomerLoginResponse(tryCustomer.getCustomerId(), tryCustomer.getType(),
                    tryCustomer.getName(), tryCustomer.getEmail(), tryCustomer.getPhone(), tryCustomer.getCreatedAt());
            if (tryCustomer.getType().equalsIgnoreCase("PERSON")) {
                response.setCpf(tryCustomer.getCpf());
                return response;
            }
            response.setCnpj(tryCustomer.getCnpj());
            return response;
        }
    }

    public void updateCustomer(CustomerUpdateRequest request) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Customer tryCustomer = session.find(Customer.class, request.getCustomerId());
            CustomerCredentials credentials = session.find(
                    CustomerCredentials.class, request.getCustomerId());
            if (tryCustomer == null ||
                    credentials == null ||
                    !BCrypt.checkpw(request.getPassword(), credentials.getPassword())) {
                throw new BadRequestException("Wrong credentials. Please try again.");
            }
            Transaction transaction = session.beginTransaction();
            try {
                if (request.getName() != null) {
                    tryCustomer.setName(request.getName());
                }
                if (request.getCnpj() != null) {
                    tryCustomer.setCnpj(request.getCnpj());
                }
                if (request.getEmail() != null) {
                    tryCustomer.setEmail(request.getEmail());
                }
                if (request.getPhone() != null) {
                    tryCustomer.setPhone(request.getPhone());
                }
                if (request.getUpdatePassword() != null) {
                    credentials.setPassword(BCrypt.hashpw(request.getUpdatePassword(), BCrypt.gensalt()));
                }
                transaction.commit();
            } catch (org.hibernate.exception.ConstraintViolationException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                String constraintName = exception.getConstraintName();
                if (constraintName != null) {
                    if (constraintName.contains("unique_customer_cnpj")) {
                        throw new ResourceAlreadyRegisteredException("Error. New CNPJ is already registered.");
                    }
                    if (constraintName.contains("unique_customer_email")) {
                        throw new ResourceAlreadyRegisteredException("Error. New email is already registered.");
                    }
                    if (constraintName.contains("unique_customer_phone")) {
                        throw new ResourceAlreadyRegisteredException("Error. New phone number already registered.");
                    }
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
}
