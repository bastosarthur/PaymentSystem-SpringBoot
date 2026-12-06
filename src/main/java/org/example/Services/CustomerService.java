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
    private static final String nameRegex =
            "^[\\p{Lu}][\\p{Ll}]*(?:['-][\\p{Lu}]" +
                    "[\\p{Ll}]*)*(?: (?:da|de|do|das|dos|e|[\\p{Lu}][\\p{Ll}]*(?:['-][\\p{Lu}][\\p{Ll}]*)*))*$";
    private static final String cnpjRegex = "^\\d{14}$";
    private static final String emailRegex = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
    private static final String passwordRegex = "^(?=.*[A-Z])\\S{8,72}$";
    private static final String cpfRegex = "^\\d{11}$";
    private static final String phoneRegex = "^[1-9]{2}9[0-9]{8}$";

    public CustomerService(CustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("CustomerService has been initialized successfully");
    }

    public void registerCustomer(CustomerRegistRequest request) {
        if (request == null ||
                request.getType() == null || request.getType().isBlank() ||
                request.getName() == null || request.getName().isBlank() ||
                request.getEmail() == null || request.getEmail().isBlank() ||
                request.getPhone() == null || request.getPhone().isBlank() ||
                request.getPassword() == null || request.getPassword().isBlank()) {
            throw new BadRequestException("All fields are required for registration");
        }
        if ((request.getCpf() == null || request.getCpf().isBlank()) &&
                (request.getCnpj() == null || request.getCnpj().isBlank())) {
            throw new BadRequestException("All fields are required for registration.");
        }

        if (!request.getType().equalsIgnoreCase("PERSON") &&
                !request.getType().equalsIgnoreCase("BUSINESS")) {
            throw new BadRequestException("Invalid customer type. Must be PERSON or BUSINESS");
        }

        if (request.getType().equalsIgnoreCase("PERSON") &&
                (request.getCpf() == null || !request.getCpf().matches(cpfRegex))) {
            throw new BadRequestException("Invalid CPF format. Must have 11 digits.");
        }
        if (request.getType().equalsIgnoreCase("BUSINESS") &&
                (request.getCnpj() == null || !request.getCnpj().matches(cnpjRegex))) {
            throw new BadRequestException("Invalid CNPJ format. Must have 14 digits.");
        }
        if (!request.getPassword().matches(passwordRegex)) {
            throw new BadRequestException("Invalid password format."); // 8+ digits letter or numbers, no space
                                                        // at least 1 UPPERCASE letter, special symbols allowed
                                                        // but not required
        }
        if (!request.getEmail().matches(emailRegex)) {
            throw new BadRequestException("Invalid email format.");
        }
        if (!request.getName().matches(nameRegex)) {
            throw new BadRequestException("Invalid name format");
        }
        if (!request.getPhone().matches(phoneRegex)) {
            throw new BadRequestException("Invalid phone number format.");
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            if (request.getType().equalsIgnoreCase("PERSON")) {
                Customer tryCustomer = customerDAO.findCustomerByCpf(session, request.getCpf());
                if (tryCustomer != null) {
                    throw new ResourceAlreadyRegisteredException("Error. Cpf already registered.");
                }
            } else if (request.getType().equalsIgnoreCase("BUSINESS")) {
                Customer tryCustomer = customerDAO.findCustomerByCnpj(session, request.getCnpj());
                if (tryCustomer != null) {
                    throw new ResourceAlreadyRegisteredException("Error. CNPJ already registered.");
                }
            }
            Transaction transaction = session.beginTransaction();

            Customer newCustomer = new Customer(
                    request.getType().toUpperCase(), request.getName(),
                    request.getEmail(), request.getPhone());
            if (request.getType().equalsIgnoreCase("PERSON")) {
                newCustomer.setCpf(request.getCpf());
            }
            if (request.getType().equalsIgnoreCase("BUSINESS")) {
                newCustomer.setCnpj(request.getCnpj());
            }
            try {
                customerDAO.persistCustomer(session, newCustomer);
                session.flush();
                String hashedPassword = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt());
                CustomerCredentials credentials = new CustomerCredentials(newCustomer.getCustomerId(), hashedPassword);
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

    public CustomerLoginResponse customerLogin(CustomerLoginRequest request) {
        if (request == null || request.getEmail() == null || request.getEmail().isBlank() ||
                request.getPassword() == null || request.getPassword().isBlank()) {
            throw new BadRequestException("Wrong credentials. Please try again.");
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Customer tryCustomer = customerDAO.findCustomerByEmail(session, request.getEmail());
            if (tryCustomer == null) {
                throw new BadRequestException("Wrong credentials. Please try again.");
            }
            CustomerCredentials credentials = customerDAO.customerLogin(session, tryCustomer.getCustomerId());
            if (!BCrypt.checkpw(request.getPassword(), credentials.getPassword())) {
                throw new BadRequestException("Wrong credentials. Please try again.");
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
        if (request == null ||
                request.getCustomerId() == null || request.getPassword() == null ||
                request.getPassword().isBlank()) {
            throw new BadRequestException("Wrong credentials. Please try again.");
        }
        if ((request.getName() == null || request.getName().isBlank()) &&
                (request.getCnpj() == null || request.getCnpj().isBlank()) &&
                (request.getEmail() == null || request.getEmail().isBlank()) &&
                (request.getPhone() == null || request.getPhone().isBlank())) {
            throw new BadRequestException("Error. Missing updatable field.");
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Customer tryCustomer = session.find(Customer.class, request.getCustomerId());
            CustomerCredentials credentials = session.find(
                    CustomerCredentials.class, request.getCustomerId());
            if (tryCustomer == null ||
                    credentials == null ||
                    !request.getPassword().matches(passwordRegex) ||
                    !BCrypt.checkpw(request.getPassword(), credentials.getPassword())) {
                throw new BadRequestException("Wrong credentials. Please try again.");
            }
            Transaction transaction = session.beginTransaction();
            try {
                if (request.getName() != null && !request.getName().isBlank()) {
                    if (!request.getName().matches(nameRegex)) {
                        throw new BadRequestException("Error. Invalid name format.");
                    }
                    tryCustomer.setName(request.getName());
                }
                if (request.getCnpj() != null && !request.getCnpj().isBlank()) {
                    if (!request.getCnpj().matches(cnpjRegex)) {
                        throw new BadRequestException("Error. Invalid CNPJ format.");
                    }
                    tryCustomer.setCnpj(request.getCnpj());
                }
                if (request.getEmail() != null && !request.getEmail().isBlank()) {
                    if (!request.getEmail().matches(emailRegex)) {
                        throw new BadRequestException("Error. Invalid email format.");
                    }
                    tryCustomer.setEmail(request.getEmail());
                }
                if (request.getPhone() != null && !request.getPhone().isBlank()) {
                    if (!request.getPhone().matches(phoneRegex)) {
                        throw new BadRequestException("Error. Invalid phone format.");
                    }
                    tryCustomer.setPhone(request.getPhone());
                }
                if (request.getUpdatePassword() != null && !request.getUpdatePassword().isBlank()) {
                    if (!request.getUpdatePassword().matches(passwordRegex)) {
                        throw new BadRequestException("Error. Invalid password format.");
                    }
                    credentials.setPassword(BCrypt.hashpw(request.getUpdatePassword(), BCrypt.gensalt()));
                }
                transaction.commit();
            } catch (org.hibernate.exception.ConstraintViolationException exception) {
                String constraintName = exception.getConstraintName();
                if (constraintName.contains("unique_customer_cnpj")) {
                    if (transaction.isActive()) {
                        transaction.rollback();
                    }
                    throw new ResourceAlreadyRegisteredException("Error. New CNPJ is already registered.");
                }
                if (constraintName.contains("unique_customer_email")) {
                    if (transaction.isActive()) {
                        transaction.rollback();
                    }
                    throw new ResourceAlreadyRegisteredException("Error. New email is already registered.");
                }
                if (constraintName.contains("unique_customer_phone")) {
                    if (transaction.isActive()) {
                        transaction.rollback();
                    }
                    throw new ResourceAlreadyRegisteredException("Error. New phone number already registered.");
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
}
