package org.example.controllers;

import org.example.dto.requests.MerchantLoginRequest;
import org.example.dto.requests.MerchantRegistRequest;
import org.example.dto.responses.MerchantLoginResponse;
import org.example.services.MerchantService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.annotation.PostConstruct;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/merchants")
public class MerchantController {

    private final MerchantService merchantService;

    public MerchantController(MerchantService merchantService) {
        this.merchantService = merchantService;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("MerchantController has been initialized successfully");
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerMerchant(@Valid @RequestBody MerchantRegistRequest request) {

        merchantService.registerMerchant(request);

        return ResponseEntity.status(HttpStatus.CREATED).body("Merchant registered successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<MerchantLoginResponse> merchantLogin(@Valid @RequestBody MerchantLoginRequest request) {

        MerchantLoginResponse response = merchantService.merchantLogin(request);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
