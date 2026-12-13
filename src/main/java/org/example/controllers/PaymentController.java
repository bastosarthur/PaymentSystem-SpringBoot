package org.example.controllers;

import org.example.dto.requests.*;
import org.example.dto.responses.PayReqResponse;
import org.example.dto.responses.PaymentResponse;
import org.example.dto.responses.WithdrawResponse;
import org.example.services.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.PostConstruct;
import jakarta.validation.Valid;

import java.util.List;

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

    @PostMapping
    public ResponseEntity<PaymentResponse> newPaymentRequest(@Valid @RequestBody NewPayment request) {

        PaymentResponse response = paymentService.createPayment(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/newpayment/newpayrequest")
    public ResponseEntity<PayReqResponse> newPayRequestForExistingPayment(
            @Valid @RequestBody NewPayReqForExistingPayment request) {

        PayReqResponse response = paymentService.newPayRequestForPayment(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/find/allpayrequestperpayment")
    public ResponseEntity<List<PayReqResponse>> allPayRequestPerPayment(
            @Valid @RequestBody AllPayReqPerPaymentRequest request) {

        List<PayReqResponse> responseList = paymentService.allPayReqPerPayment(request);

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @PostMapping("/find/customer/allpayrequests")
    public ResponseEntity<List<PayReqResponse>> allCustomerPayRequests(
            @Valid @RequestBody AllCustomerPayRequests request) {

        List<PayReqResponse> responseList = paymentService.allCustomerPayRequests(request);

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @PostMapping("/completed")
    public ResponseEntity<PayReqResponse> completedPayment(@Valid @RequestBody CompletedPaymentRequest request) {

        PayReqResponse response = paymentService.completePayment(request);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<WithdrawResponse> balanceWithdraw(@Valid @RequestBody WithdrawRequest request) {

        WithdrawResponse response = paymentService.balanceWithdraw(request);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

}
