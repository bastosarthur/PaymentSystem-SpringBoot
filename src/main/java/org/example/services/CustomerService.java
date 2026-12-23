package org.example.services;

import org.example.enums.CustomerType;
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
        Customer newCustomer = new Customer(
                request.getType(), request.getName(), request.getEmail(), request.getPhone());

        if (customerRep.existsByEmailIgnoreCase(request.getEmail())) {
            throw new ResourceAlreadyRegisteredException(ErrorMessages.EMAIL_ALREADY_REGISTERED);
        }

        if (customerRep.existsByPhone(request.getPhone())) {
            throw new ResourceAlreadyRegisteredException(ErrorMessages.PHONE_ALREADY_REGISTERED);
        }

        if (request.getType().equals(CustomerType.PERSON)) {
            if (customerRep.existsByCpf(request.getCpf())) {
                throw new ResourceAlreadyRegisteredException(ErrorMessages.CPF_ALREADY_REGISTERED);
            }
            newCustomer.setCpf(request.getCpf());
        } else if (request.getType().equals(CustomerType.BUSINESS)) {
            if (customerRep.existsByCnpj(request.getCnpj())) {
                throw new ResourceAlreadyRegisteredException(ErrorMessages.CNPJ_ALREADY_REGISTERED);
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
                .orElseThrow(InvalidCredentialsException::new);

        CustomerCredentials credentials = customerCredRep.findById(tryCustomer.getCustomerId())
                .orElseThrow(InvalidCredentialsException::new);

        if (!BCrypt.checkpw(request.getPassword(), credentials.getPassword())) {
            throw new InvalidCredentialsException();
        }

        CustomerLoginResponse response = new CustomerLoginResponse(tryCustomer.getCustomerId(), tryCustomer.getType(),
                tryCustomer.getName(), tryCustomer.getEmail(), tryCustomer.getPhone(), tryCustomer.getCreatedAt());
        if (tryCustomer.getType().equals(CustomerType.PERSON)) {
            response.setCpf(tryCustomer.getCpf());
            return response;
        }
        response.setCnpj(tryCustomer.getCnpj());
        return response;

    }

    @Transactional
    public void updateCustomer(CustomerUpdateRequest request) {

        Customer tryCustomer = customerRep.findById(request.getCustomerId())
                .orElseThrow(InvalidCredentialsException::new);
        CustomerCredentials credentials = customerCredRep.findById(request.getCustomerId())
                .orElseThrow(InvalidCredentialsException::new);

        if (!BCrypt.checkpw(request.getPassword(), credentials.getPassword())) {
            throw new InvalidCredentialsException();
        }

        if (request.getName() != null) {
            tryCustomer.setName(request.getName());
        }
        if (CustomerType.BUSINESS.equals(tryCustomer.getType()) && request.getCnpj() != null) {
            if (request.getCnpj().equals(tryCustomer.getCnpj()) || customerRep.existsByCnpj(request.getCnpj())) {
                throw new ResourceAlreadyRegisteredException(ErrorMessages.CNPJ_ALREADY_REGISTERED);
            }
            tryCustomer.setCnpj(request.getCnpj());
        }
        if (request.getEmail() != null) {
            if (request.getEmail().equals(tryCustomer.getEmail()) ||
                    customerRep.existsByEmailIgnoreCase(request.getEmail())) {
                throw new ResourceAlreadyRegisteredException(ErrorMessages.EMAIL_ALREADY_REGISTERED);
            }
            tryCustomer.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) {
            if (request.getPhone().equals(tryCustomer.getPhone()) ||
                    customerRep.existsByPhone(request.getPhone())) {
                throw new ResourceAlreadyRegisteredException(ErrorMessages.PHONE_ALREADY_REGISTERED);
            }
            tryCustomer.setPhone(request.getPhone());
        }
        if (request.getUpdatePassword() != null) {
            credentials.setPassword(BCrypt.hashpw(request.getUpdatePassword(), BCrypt.gensalt()));
        }
    }

}
