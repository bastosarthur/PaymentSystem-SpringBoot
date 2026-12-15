package org.example.controllers;

import org.example.dto.ValidationPatterns;
import org.example.dto.projections.*;
import org.example.dto.responses.*;
import org.example.dto.requests.*;
import org.example.services.PaymentQueryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import jakarta.annotation.PostConstruct;
import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import jakarta.annotation.PostConstruct;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/query")
@Validated
public class PaymentQueryController {

    private final PaymentQueryService queryService;

    public PaymentQueryController(PaymentQueryService queryService) {
        this.queryService = queryService;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("PaymentQueryController has been initialized successfully.");
    }

    @GetMapping("/customer/{customerId}/payments/all")
    public ResponseEntity<List<PaymentSummary>> allCustomerPayments(
            @PathVariable @Positive @Min(value = 10000) Long customerId) {

        List<PaymentSummary> responseList = queryService.allCustomerPayments(customerId);

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping("/customer/{customerId}/payrequests/all")
    public ResponseEntity<List<PaymentRequestSummary>> allCustomerPayRequests(
            @PathVariable @Positive @Min(value = 10000) Long customerId) {

        List<PaymentRequestSummary> responseList = queryService.allCustomerPayRequests(customerId);

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping("/customer/{customerId}/payments/status")
    public ResponseEntity<List<PaymentSummary>> customerPaymentsByStatus(
            @PathVariable @Positive @Min(value = 10000) Long customerId,
            @RequestParam @Pattern(regexp = ValidationPatterns.PAYMENT_STATUS_REGEX) String status) {

        List<PaymentSummary> responseList = queryService.customerPaymentsByStatus(customerId, status);

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping("/customer/{customerId}/payrequests/payment")
    public ResponseEntity<List<PaymentRequestSummary>> allPayRequestsPerPayment(
            @PathVariable @Min(value = 10000) Long customerId,
            @RequestParam @Min(value = 500000) Long paymentId) {

        List<PaymentRequestSummary> responseList = queryService.allPayRequestsPerPayment(customerId, paymentId);

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping("/customer/{customerId}/payrequests/date")
    public ResponseEntity<List<PaymentRequestSummary>> customerPayRequestsByDate(
            @PathVariable @Min(value = 10000) Long customerId,
            @RequestParam @PastOrPresent LocalDate date) {

        List<PaymentRequestSummary> responseList = queryService.customerPayRequestsByDate(customerId, date);

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping("/customer/{customerId}/payments/date")
    public ResponseEntity<List<PaymentSummary>> customerPaymentsByDate(
            @PathVariable @Positive @Min(value = 10000) Long customerId,
            @RequestParam @PastOrPresent LocalDate date) {

        List<PaymentSummary> responseList = queryService.customerPaymentsByDate(customerId, date);

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping("/customer/{customerId}/payrequests/status")
    public ResponseEntity<List<PaymentRequestSummary>> customerPayRequestsByStatus(
            @PathVariable @Min(value = 10000) Long customerId,
            @RequestParam @Pattern(regexp = ValidationPatterns.PAY_REQUEST_STATUS_REGEX) String status) {

        List<PaymentRequestSummary> responseList = queryService.customerPayRequestsByStatus(customerId, status);

        return ResponseEntity.status(HttpStatus.OK).body(responseList);

    }

    @GetMapping("/merchant/{merchantId}/payments/completed")
    public ResponseEntity<List<PaymentSummary>> allMerchantReceivedPayments(
            @PathVariable @Positive @Min(value = 1000) Long merchantId) {

        List<PaymentSummary> responseList = queryService.allMerchantReceivedPayments(merchantId);

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping("/merchant/{merchantId}/payments/date")
    public ResponseEntity<List<PaymentSummary>> merchantPaymentsByDate(
            @PathVariable @Min(value = 1000) Long merchantId,
            @RequestParam @PastOrPresent LocalDate date) {

        List<PaymentSummary> responseList = queryService.merchantPaymentsByDate(merchantId, date);

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping("/merchant/{merchantId}/payments/status")
    public ResponseEntity<List<PaymentSummary>> merchantPaymentsByStatus(
            @PathVariable @Min(value = 1000) Long merchantId,
            @RequestParam @Pattern(regexp = ValidationPatterns.PAYMENT_STATUS_REGEX) String status) {

        List<PaymentSummary> responseList = queryService.merchantPaymentsByStatus(merchantId, status);

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping("/merchant/{merchantId}/payrequests/all")
    public ResponseEntity<List<PaymentRequestSummary>> allMerchantPayRequests(
            @PathVariable @Min(value = 1000) Long merchantId) {

        List<PaymentRequestSummary> responseList = queryService.allMerchantPayRequests(merchantId);

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping("/merchant/{merchantId}/payrequests/status")
    public ResponseEntity<List<PaymentRequestSummary>> merchantPayRequestsByStatus(
            @PathVariable @Min(value = 1000) Long merchantId,
            @RequestParam @Pattern(regexp = ValidationPatterns.PAY_REQUEST_STATUS_REGEX) String status) {

        List<PaymentRequestSummary> responseList = queryService.merchantPayRequestsByStatus(merchantId, status);

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping("/merchant/{merchantId}/payrequests/date")
    public ResponseEntity<List<PaymentRequestSummary>> merchantPayRequestsByDate(
            @PathVariable @Min(value = 1000) Long merchantId,
            @RequestParam @PastOrPresent LocalDate date) {

        List<PaymentRequestSummary> responseList = queryService.merchantPayRequestsByDate(merchantId, date);

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    // Analytics & Reports //

    @GetMapping("/analytics/payrequests/status/percentage")
    public ResponseEntity<List<StatusPercentage>> payRequestsPercentageByStatus() {

        List<StatusPercentage> responseList = queryService.payRequestsPercentageByStatus();

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping("/analytics/payments/status/sum")
    public ResponseEntity<List<StatusSum>> sumPaymentsByStatus() {

        List<StatusSum> responseList = queryService.sumPaymentsByStatus();

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping("/analytics/payments/status/percentage")
    public ResponseEntity<List<StatusPercentage>> paymentsPercentageByStatus() {

        List<StatusPercentage> responseList = queryService.paymentsPercentageByStatus();

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping("/analytics/payments/status/avg")
    public ResponseEntity<List<StatusAverage>> avgPaymentsByStatus() {

        List<StatusAverage> responseList = queryService.avgPaymentsByStatus();

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }




}
