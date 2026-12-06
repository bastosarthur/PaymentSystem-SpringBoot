package org.example.Services;

import org.example.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import org.example.DAOs.*;
import org.example.DTOs.*;
import org.example.Exceptions.*;
import org.example.Entities.*;
import java.util.List;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Service
public class PaymentService {

    private final PaymentDAO paymentDAO;
    private final MerchantDAO merchantDAO;
    private final CustomerDAO customerDAO;
    private final PaymentRequestDAO payRequestDAO;

    public PaymentService(PaymentDAO paymentDAO, MerchantDAO merchantDAO,
                          CustomerDAO customerDAO, PaymentRequestDAO payRequestDAO) {
        this.paymentDAO = paymentDAO;
        this.merchantDAO = merchantDAO;
        this.customerDAO = customerDAO;
        this. payRequestDAO = payRequestDAO;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("PaymentService has been initialized successfully");
    }

    public PaymentResponse createPayment(NewPayment request) {
        if (request == null ||
                request.getRecipientId() == null || request.getPayerId() == null ||
                request.getAmount() == null || (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) ||
                request.getPaymentMethod() == null || request.getPaymentMethod().isBlank()) {
            throw new BadRequestException("Incomplete payment information. Please try again.");
        }
        if (!request.getPaymentMethod().equalsIgnoreCase("PIX") &&
                !request.getPaymentMethod().equalsIgnoreCase("CREDIT CARD") &&
                        !request.getPaymentMethod().equalsIgnoreCase("BOLETO")) {
            throw new BadRequestException("Error. Invalid payment method.");
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Merchant tryMerchant = session.find(Merchant.class, request.getRecipientId());
            Customer tryCustomer = session.find(Customer.class, request.getPayerId());
            if (tryMerchant == null || tryCustomer == null) {
                throw new ResourceNotFoundException("Customer or Business not found. Please try again");
            }
            Transaction transaction = session.beginTransaction();
            PaymentRequest payRequest = new PaymentRequest(
                    tryMerchant, tryCustomer, request.getAmount(), request.getPaymentMethod());
            Payment payment = new Payment(payRequest);
            try {
                paymentDAO.persistPayment(session, payment);
                session.flush();
                payRequestDAO.persistPaymentRequest(session, payRequest);
                transaction.commit();
                return new PaymentResponse(
                        payment.getPaymentId(), payRequest.getPayRequestId(), payRequest.getExpirationDate(),
                        payRequest.getAmount(), payRequest.getPaymentMethod());
            } catch (org.hibernate.exception.ConstraintViolationException exception) {
                String constraintName = exception.getConstraintName();
                if (constraintName != null) {
                    if (exception.getConstraintName().contains("valid_pay_request_amount")) {
                        if (transaction.isActive()) {
                            transaction.rollback();
                        }
                        throw new BadRequestException("Error. Invalid payment amount.");
                    }
                    if (exception.getConstraintName().contains("valid_payment_method")) {
                        if (transaction.isActive()) {
                            transaction.rollback();
                        }
                        throw new BadRequestException("Error. Invalid payment method.");
                    }
                }
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    public PaymentResponse newPayRequestForPayment(NewPayReqForExistingPayment request) {
        if (request.getMerchantId() == null || request.getPaymentId() == null ||
                request.getPaymentMethod() == null || request.getPaymentMethod().isBlank()) {
            throw new BadRequestException("Error: Invalid request. Please try again");
        }
        if (!request.getPaymentMethod().equalsIgnoreCase("PIX") &&
                !request.getPaymentMethod().equalsIgnoreCase("BOLETO") &&
                !request.getPaymentMethod().equalsIgnoreCase("CREDIT CARD")) {
            throw new BadRequestException("Error: Invalid payment method. please try again.");
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Payment payment = paymentDAO.findPayment(session, request.getPaymentId());
            if (payment == null) {
                throw new ResourceNotFoundException("Error: payment not found.");
            }
            if (payment.getStatus().equalsIgnoreCase("APPROVED") ||
                    payment.getStatus().equalsIgnoreCase("FAILED")) {
                throw new BadRequestException(
                        "Error: can't create new Payment Request for APPROVED or FAILED Payments");
            }
            PaymentRequest oldPayRequest = payRequestDAO.findSinglePayRequest(session, payment.getPaymentId());
            //Merchant merchant = oldPayRequest.getRecipient();
            ///Customer customer = oldPayRequest.getSender();
            PaymentRequest newPayRequest = new PaymentRequest(
                    oldPayRequest.getRecipient(), oldPayRequest.getSender(), oldPayRequest.getAmount(),
                    request.getPaymentMethod());
            newPayRequest.setPayment(payment);

            Transaction transaction = session.beginTransaction();
            try {
                payRequestDAO.persistPaymentRequest(session, newPayRequest);
                session.flush();
                payment.addPaymentRequest(newPayRequest);
                transaction.commit();
                return new PaymentResponse(
                        payment.getPaymentId(), newPayRequest.getPayRequestId(),
                        newPayRequest.getExpirationDate(), newPayRequest.getAmount(),
                        newPayRequest.getPaymentMethod());
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }
}
