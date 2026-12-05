package org.example.Controllers;

import org.example.Services.*;
import org.example.DAOs.*;
import org.example.DTOs.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.PostConstruct;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("PaymentController has been initialized successfully");
    }

    @PostMapping("/newpayment")
    public ResponseEntity<?> newPaymentRequest(@RequestBody NewPayment request) {

        Long paymentId = paymentService.createPayment(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(paymentId);
    }

}
