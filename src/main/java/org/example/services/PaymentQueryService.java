package org.example.services;

import org.example.dto.projections.*;
import org.example.dto.responses.PayReqResponse;
import org.example.dto.responses.PaymentResponse;
import org.example.enums.PayRequestStatus;
import org.example.enums.PaymentStatus;
import org.example.repositories.*;
import org.example.exceptions.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.PostConstruct;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


@Service
public class PaymentQueryService {

    private final PaymentRepository paymentRep;
    private final CustomerRepository customerRep;
    private final MerchantRepository merchantRep;
    private final PaymentRequestRepository payRequestRep;

    public PaymentQueryService(
            PaymentRepository paymentRep, CustomerRepository customerRep,
            MerchantRepository merchantRep, PaymentRequestRepository payRequestRep) {
        this.paymentRep = paymentRep;
        this.customerRep = customerRep;
        this.merchantRep = merchantRep;
        this.payRequestRep = payRequestRep;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("PaymentQueryService has been initialized successfully.");
    }

    @Transactional(readOnly = true)
    public List<PaymentSummary> allCustomerPayments(Long customerId) {

        if (!customerRep.existsById(customerId)) {
            throw new ResourceNotFoundException(ErrorMessages.CUSTOMER_NOT_FOUND);
        }
        return paymentRep.allCustomerPayments(customerId);
    }

    @Transactional(readOnly = true)
    public List<PaymentRequestSummary> allCustomerPayRequests(Long customerId) {

        if (!customerRep.existsById(customerId)) {
            throw new ResourceNotFoundException(ErrorMessages.CUSTOMER_NOT_FOUND);
        }
        return payRequestRep.allCustomerPayRequests(customerId);

    }

    @Transactional(readOnly = true)
    public List<PaymentRequestSummary> allPayRequestsPerPayment(Long customerId, Long paymentId) {

        if (!customerRep.existsById(customerId)) {
            throw new ResourceNotFoundException(ErrorMessages.CUSTOMER_NOT_FOUND);
        }
        if (!paymentRep.existsById(paymentId)) {
            throw new ResourceNotFoundException(ErrorMessages.PAYMENT_NOT_FOUND);
        }
        List<PaymentRequestSummary> responseList = payRequestRep.allPaymentRequestsPerPayment(paymentId);
        PaymentRequestSummary response = responseList.getFirst();
        if (!response.getCustomerId().equals(customerId)) {
            throw new ResourceNotReachableException();
        }
        return responseList;
    }

    @Transactional(readOnly = true)
    public List<PaymentSummary> customerPaymentsByStatus(Long customerId, PaymentStatus status) {

        if (!customerRep.existsById(customerId)) {
            throw new ResourceNotFoundException(ErrorMessages.CUSTOMER_NOT_FOUND);
        }
        return paymentRep.customerPaymentsByStatus(customerId, status);
    }

    @Transactional(readOnly = true)
    public List<PaymentSummary> customerPaymentsByDate(Long customerId, LocalDate date) {

        if (!customerRep.existsById(customerId)) {
            throw new ResourceNotFoundException(ErrorMessages.CUSTOMER_NOT_FOUND);
        }
        return paymentRep.customerPaymentsByDate(customerId, date);
    }

    @Transactional(readOnly = true)
    public List<PaymentRequestSummary> customerPayRequestsByStatus(Long customerId, PayRequestStatus status) {

        if (!customerRep.existsById(customerId)) {
            throw new ResourceNotFoundException(ErrorMessages.CUSTOMER_NOT_FOUND);
        }
        return payRequestRep.customerPayRequestsByStatus(customerId, status);
    }

    @Transactional(readOnly = true)
    public List<PaymentRequestSummary> customerPayRequestsByDate(Long customerId, LocalDate date) {

        if (!customerRep.existsById(customerId)) {
            throw new ResourceNotFoundException(ErrorMessages.CUSTOMER_NOT_FOUND);
        }
        return payRequestRep.customerPayRequestsByDate(customerId, date);
    }

    @Transactional(readOnly = true)
    public List<PaymentSummary> allMerchantReceivedPayments(Long merchantId) {

        if (!merchantRep.existsById(merchantId)) {
            throw new ResourceNotFoundException(ErrorMessages.MERCHANT_NOT_FOUND);
        }
        return paymentRep.allMerchantReceivedPayments(merchantId);
    }

    @Transactional(readOnly = true)
    public List<PaymentSummary> merchantPaymentsByDate(Long merchantId, LocalDate date) {

        if (!merchantRep.existsById(merchantId)) {
            throw new ResourceNotFoundException(ErrorMessages.MERCHANT_NOT_FOUND);
        }
        return paymentRep.merchantPaymentsByDate(merchantId, date);
    }

    @Transactional(readOnly = true)
    public List<PaymentSummary> merchantPaymentsByStatus(Long merchantId, PaymentStatus status) {

        if (!merchantRep.existsById(merchantId)) {
            throw new ResourceNotFoundException(ErrorMessages.MERCHANT_NOT_FOUND);
        }
        return paymentRep.merchantPaymentsByStatus(merchantId, status);
    }

    @Transactional(readOnly = true)
    public List<PaymentRequestSummary> allMerchantPayRequests(Long merchantId) {

        if (!merchantRep.existsById(merchantId)) {
            throw new ResourceNotFoundException(ErrorMessages.MERCHANT_NOT_FOUND);
        }
        return payRequestRep.allMerchantPayRequests(merchantId);
    }

    @Transactional(readOnly = true)
    public List<PaymentRequestSummary> merchantPayRequestsByStatus(Long merchantId, PayRequestStatus status) {

        if (!merchantRep.existsById(merchantId)) {
            throw new ResourceNotFoundException(ErrorMessages.MERCHANT_NOT_FOUND);
        }
        return payRequestRep.merchantPayRequestsByStatus(merchantId, status);
    }

    @Transactional(readOnly = true)
    public List<PaymentRequestSummary> merchantPayRequestsByDate(Long merchantId, LocalDate date) {

        if (!merchantRep.existsById(merchantId)) {
            throw new ResourceNotFoundException(ErrorMessages.MERCHANT_NOT_FOUND);
        }
        return payRequestRep.merchantPayRequestsByDate(merchantId, date);
    }

    @Transactional(readOnly = true)
    public List<StatusPercentage> payRequestsPercentageByStatus() {

        return payRequestRep.payRequestsPercentageByStatus();
    }

    @Transactional(readOnly = true)
    public List<StatusSum> sumPaymentsByStatus() {

        return paymentRep.sumPaymentsByStatus();
    }

    @Transactional(readOnly = true)
    public List<StatusPercentage> paymentsPercentageByStatus() {

        return paymentRep.paymentsPercentageByStatus();
    }

    @Transactional(readOnly = true)
    public List<StatusAverage> avgPaymentsByStatus() {

        return paymentRep.avgPaymentsByStatus();
    }

















}
