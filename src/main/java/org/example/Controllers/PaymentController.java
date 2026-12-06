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
    public ResponseEntity<PaymentResponse> newPaymentRequest(@RequestBody NewPayment request) {

        PaymentResponse response = paymentService.createPayment(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/newpayment/newpayrequest")
    public ResponseEntity<PaymentResponse> newPayRequestForExistingPayment(
            @RequestBody NewPayReqForExistingPayment request) {

        PaymentResponse response = paymentService.newPayRequestForPayment(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

}
