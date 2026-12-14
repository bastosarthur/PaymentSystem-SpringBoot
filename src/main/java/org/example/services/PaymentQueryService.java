package org.example.services;

import org.example.dto.*;
import org.example.dto.requests.AllCustomerPayRequests;
import org.example.dto.requests.AllPayReqPerPaymentRequest;
import org.example.dto.responses.PayReqResponse;
import org.example.dto.responses.PaymentResponse;
import org.example.repositories.*;
import org.example.exceptions.*;
import org.example.entities.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.PostConstruct;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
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
    public List<PaymentResponse> allCustomerPayments(Long customerId) {

        if (!customerRep.existsById(customerId)) {
            throw new ResourceNotFoundException(ErrorMessages.CUSTOMER_NOT_FOUND);
        }
        return paymentRep.allCustomerPayments(customerId);
    }

    @Transactional(readOnly = true)
    public List<PayReqResponse> allCustomerPayRequests(Long customerId) {

        if (!customerRep.existsById(customerId)) {
            throw new ResourceNotFoundException(ErrorMessages.CUSTOMER_NOT_FOUND);
        }
        return payRequestRep.allCustomerPayRequests(customerId);

    }

    @Transactional(readOnly = true)
    public List<PayReqResponse> allPayReqPerPayment(AllPayReqPerPaymentRequest request) {

        List<PaymentRequest> payRequestList = payRequestRep.allPaymentRequestsPerPayment(request.getPaymentId());
        if (payRequestList.isEmpty()) {
            throw new ResourceNotFoundException(ErrorMessages.PAYMENT_REQUEST_NOT_FOUND);
        }
        PaymentRequest singlePayRequest = payRequestList.getFirst();
        if (request.getMerchantId() == null && request.getCustomerId() == null) {
            throw new ResourceNotReachableException(ErrorMessages.ACCESS_DENIED);
        }
        if (request.getMerchantId() != null &&
                !request.getMerchantId().equals(singlePayRequest.getRecipient().getMerchantId())) {
            throw new ResourceNotReachableException(ErrorMessages.ACCESS_DENIED);
        }
        if (request.getCustomerId() != null &&
                !request.getCustomerId().equals(singlePayRequest.getSender().getCustomerId())) {
            throw new ResourceNotReachableException(ErrorMessages.ACCESS_DENIED);
        }

        List<PayReqResponse> responseList = new ArrayList<>();

        for (PaymentRequest payRequest : payRequestList) {
            responseList.add(new PayReqResponse(
                    payRequest.getPayment().getPaymentId(), payRequest.getPayRequestId(), payRequest.getStatus(),
                    payRequest.getRecipient().getMerchantId(), payRequest.getSender().getCustomerId(),
                    payRequest.getAmount(), payRequest.getPaymentMethod(), payRequest.getCreatedAt(),
                    payRequest.getExpirationDate()));
        }
        return responseList;
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> customerPaymentsByStatus(Long customerId, String status) {

        if (!customerRep.existsById(customerId)) {
            throw new ResourceNotFoundException(ErrorMessages.CUSTOMER_NOT_FOUND);
        }
        return paymentRep.customerPaymentsByStatus(customerId, status.toUpperCase());
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> customerPaymentsByDate(Long customerId, LocalDate date) {

        if (!customerRep.existsById(customerId)) {
            throw new ResourceNotFoundException(ErrorMessages.CUSTOMER_NOT_FOUND);
        }
        return paymentRep.customerPaymentsByDate(customerId, date);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> allMerchantReceivedPayments(Long merchantId) {

        if (!merchantRep.existsById(merchantId)) {
            throw new ResourceNotFoundException(ErrorMessages.MERCHANT_NOT_FOUND);
        }
        return paymentRep.allMerchantReceivedPayments(merchantId);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> merchantPaymentsByDate(Long merchantId, LocalDate date) {

        if (!merchantRep.existsById(merchantId)) {
            throw new ResourceNotFoundException(ErrorMessages.MERCHANT_NOT_FOUND);
        }
        return paymentRep.merchantPaymentsByDate(merchantId, date);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> merchantPaymentsByStatus(Long merchantId, String status) {

        if (!merchantRep.existsById(merchantId)) {
            throw new ResourceNotFoundException(ErrorMessages.MERCHANT_NOT_FOUND);
        }
        return paymentRep.merchantPaymentsByStatus(merchantId, status.toUpperCase());
    }

















}
