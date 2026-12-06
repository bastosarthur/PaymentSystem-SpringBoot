package org.example.Controllers;

import org.example.Services.CustomerService;
import org.example.DTOs.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.PostConstruct;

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
    public ResponseEntity<CustomerLoginResponse> customerLogin(@RequestBody CustomerLoginRequest loginRequest) {

        CustomerLoginResponse loginResponse = customerService.customerLogin(loginRequest);

        return ResponseEntity.status(HttpStatus.OK).body(loginResponse);
    }

    @PostMapping("/update")
    public ResponseEntity<String> customerLogin(@RequestBody CustomerUpdateRequest request) {

        customerService.updateCustomer(request);

        return ResponseEntity.status(HttpStatus.OK).body("Customer updated successfully.");
    }
}
