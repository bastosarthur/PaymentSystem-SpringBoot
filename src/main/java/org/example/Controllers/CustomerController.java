package org.example.Controllers;

import org.example.Services.CustomerService;
import org.springframework.stereotype.Controller;
import org.example.DTOs.*;
import org.example.DAOs.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.PostConstruct;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("CustomerController has been initialized successfully");
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerCustomer(@RequestBody CustomerRegistRequest request) {

        customerService.registerCustomer(request);

        return ResponseEntity.status(HttpStatus.CREATED).body("Customer registered successfully."); // Status 201
    }

    @PostMapping("/login")
    public ResponseEntity<CustomerResponse> customerLogin(@RequestBody CustomerLoginRequest loginRequest) {

        CustomerResponse loginResponse = customerService.customerLogin(loginRequest);

        return ResponseEntity.status(HttpStatus.OK).body(loginResponse);
    }
}
