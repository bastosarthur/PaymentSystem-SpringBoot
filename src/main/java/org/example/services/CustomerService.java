package org.example.services;

import org.example.repositories.CustomerRepository;
import org.example.repositories.CustomerCredentialsRepository;
import org.example.dto.requests.*;
import org.example.dto.responses.CustomerLoginResponse;
import org.example.entities.*;
import org.example.exceptions.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.PostConstruct;
import org.example.*;
import org.mindrot.jbcrypt.BCrypt;

@Service
public class CustomerService {

    private final CustomerRepository customerRep;
    private final CustomerCredentialsRepository customerCredRep;

    public CustomerService(CustomerRepository customerRep, CustomerCredentialsRepository customerCredRep) {
        this.customerRep = customerRep;
        this.customerCredRep = customerCredRep;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("CustomerService has been initialized successfully");
    }


    @Transactional
    public void registerCustomer(CustomerRegistRequest request) {
        String type = request.getType().toUpperCase();
        Customer newCustomer = new Customer(type, request.getName(), request.getEmail(), request.getPhone());

        if (customerRep.existsByEmailIgnoreCase(request.getEmail())) {
            throw new ResourceAlreadyRegisteredException("Error: Email already registered.");
        }

        if (customerRep.existsByPhone(request.getPhone())) {
            throw new ResourceAlreadyRegisteredException("Error: Phone already registered.");
        }

        if (type.equals("PERSON")) {
            if (customerRep.existsByCpf(request.getCpf())) {
                throw new ResourceAlreadyRegisteredException("Error: Cpf already registered.");
            }
            newCustomer.setCpf(request.getCpf());
        } else if (type.equals("BUSINESS")) {
            if (customerRep.existsByCnpj(request.getCnpj())) {
                throw new ResourceAlreadyRegisteredException("Error: CNPJ already registered.");
            }
            newCustomer.setCnpj(request.getCnpj());
        }

        customerRep.save(newCustomer);
        String hashedPassword = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt());
        CustomerCredentials credentials = new CustomerCredentials(newCustomer.getCustomerId(), hashedPassword);
        customerCredRep.save(credentials);
    }

    @Transactional(readOnly = true)
    public CustomerLoginResponse customerLogin(CustomerLoginRequest request) {

        Customer tryCustomer = customerRep.findByEmailIgnoreCase(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException(CustomerLoginRequest.WRONG_CREDENTIALS_MSG));

        CustomerCredentials credentials = customerCredRep.findById(tryCustomer.getCustomerId())
                .orElseThrow(() -> new InvalidCredentialsException(CustomerLoginRequest.WRONG_CREDENTIALS_MSG));

        if (!BCrypt.checkpw(request.getPassword(), credentials.getPassword())) {
            throw new InvalidCredentialsException(CustomerLoginRequest.WRONG_CREDENTIALS_MSG);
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

    @Transactional
    public void updateCustomer(CustomerUpdateRequest request) {

        Customer tryCustomer = customerRep.findById(request.getCustomerId())
                .orElseThrow(() -> new InvalidCredentialsException(CustomerLoginRequest.WRONG_CREDENTIALS_MSG));
        CustomerCredentials credentials = customerCredRep.findById(request.getCustomerId())
                .orElseThrow(() -> new InvalidCredentialsException(CustomerLoginRequest.WRONG_CREDENTIALS_MSG));

        if (!BCrypt.checkpw(request.getPassword(), credentials.getPassword())) {
            throw new InvalidCredentialsException(CustomerLoginRequest.WRONG_CREDENTIALS_MSG);
        }

        if (request.getName() != null) {
            tryCustomer.setName(request.getName());
        }
        if ("BUSINESS".equalsIgnoreCase(tryCustomer.getType()) && request.getCnpj() != null &&
                !customerRep.existsByCnpj(request.getCnpj())) {
            tryCustomer.setCnpj(request.getCnpj());
        }
        if (request.getEmail() != null) {
            if (customerRep.existsByEmailIgnoreCase(request.getEmail())) {
                throw new ResourceAlreadyRegisteredException("New email already registered.");
            }
            tryCustomer.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) {
            if (customerRep.existsByPhone(request.getPhone())) {
                throw new ResourceAlreadyRegisteredException("New phone already registered.");
            }
            tryCustomer.setPhone(request.getPhone());
        }
        if (request.getUpdatePassword() != null) {
            credentials.setPassword(BCrypt.hashpw(request.getUpdatePassword(), BCrypt.gensalt()));
        }
    }

}
