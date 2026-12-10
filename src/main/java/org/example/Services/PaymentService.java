package org.example.Services;

import org.example.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import org.example.DAOs.*;
import org.example.DTOs.*;
import org.example.Exceptions.*;
import org.example.Entities.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

@Service
public class PaymentService {

    private final PaymentDAO paymentDAO;
    private final MerchantDAO merchantDAO;
    private final CustomerDAO customerDAO;
    private final PaymentRequestDAO payRequestDAO;
    private final FinancialLedgerDAO ledgerDAO;
    private final WithdrawnDAO withdrawnDAO;
    private static final String passwordRegex = "^(?=.*[A-Z])\\S{8,72}$";

    public PaymentService(PaymentDAO paymentDAO, MerchantDAO merchantDAO, WithdrawnDAO withdrawnDAO,
                          CustomerDAO customerDAO, PaymentRequestDAO payRequestDAO, FinancialLedgerDAO ledgerDAO) {
        this.paymentDAO = paymentDAO;
        this.merchantDAO = merchantDAO;
        this.withdrawnDAO = withdrawnDAO;
        this.customerDAO = customerDAO;
        this.payRequestDAO = payRequestDAO;
        this.ledgerDAO = ledgerDAO;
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
                session.flush();
                MerchantAccount merchantAcc = session.find(
                        MerchantAccount.class, payRequest.getRecipient().getMerchantId());
                merchantAcc.setPendingBalance(merchantAcc.getPendingBalance().add(payRequest.getAmount()));
                transaction.commit();
                PayReqResponse payReq = new PayReqResponse(
                        payment.getPaymentId(), payRequest.getPayRequestId(), payRequest.getStatus(),
                        payRequest.getRecipient().getMerchantId(), payRequest.getSender().getCustomerId(),
                        payRequest.getAmount(), payRequest.getPaymentMethod(), payRequest.getCreatedAt(),
                        payRequest.getExpirationDate());
                return new PaymentResponse(
                        payment.getPaymentId(), payRequest.getAmount(), payReq);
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

    public PayReqResponse newPayRequestForPayment(NewPayReqForExistingPayment request) {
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
            if (!oldPayRequest.getRecipient().getMerchantId().equals(request.getMerchantId())) {
                throw new ResourceNotReachableException("Access denied to the requested resource");
            }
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
                return new PayReqResponse(
                        payment.getPaymentId(), newPayRequest.getPayRequestId(), newPayRequest.getStatus(),
                        newPayRequest.getRecipient().getMerchantId(), newPayRequest.getSender().getCustomerId(),
                        newPayRequest.getAmount(), newPayRequest.getPaymentMethod(), newPayRequest.getCreatedAt(),
                        newPayRequest.getExpirationDate());
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    public List<PayReqResponse> allPayReqPerPayment(AllPayReqPerPaymentRequest request) {

        if (request == null ||
                (request.getMerchantId() == null && request.getCustomerId() == null) ||
                request.getPaymentId() == null ||
                (request.getPassword() == null || request.getPassword().isBlank())) {
            throw new BadRequestException("Error: incomplete request.");
        }

        if (!request.getPassword().matches(passwordRegex)) {
            throw new BadRequestException("Wrong credentials. Please try again.");
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            if (request.getCustomerId() != null) {
                CustomerCredentials custCredentials = session.find(
                        CustomerCredentials.class, request.getCustomerId());
                if (custCredentials == null ||
                        !BCrypt.checkpw(request.getPassword(), custCredentials.getPassword())) {
                    throw new BadRequestException("Wrong credentials. Please try again.");
                }
            }
            if (request.getMerchantId() != null) {
                MerchantCredentials merchantCredentials = session.find(
                        MerchantCredentials.class, request.getMerchantId());
                if (merchantCredentials == null ||
                        !BCrypt.checkpw(request.getPassword(), merchantCredentials.getPassword())) {
                    throw new BadRequestException("Wrong credentials. Please try again.");
                }
            }
            Payment payment = paymentDAO.findPayment(session, request.getPaymentId());
            if (payment == null) {
                throw new ResourceNotFoundException("Error: payment not found.");
            }

            List<PaymentRequest> payRequestList =
                    payRequestDAO.findPaymentRequestsPerPayment(session, request.getPaymentId());
            PaymentRequest checkRequest = null;

            boolean isAuthorized = false;

            for (PaymentRequest pr : payRequestList) {
                if (request.getCustomerId() != null) {
                    if (request.getCustomerId().equals(pr.getSender().getCustomerId())) {
                        isAuthorized = true;
                        break;
                    }
                }

                if (request.getMerchantId() != null) {
                    if (request.getMerchantId().equals(pr.getRecipient().getMerchantId())) {
                        isAuthorized = true;
                        break;
                    }
                }
            }
            if (!isAuthorized) {
                throw new ResourceNotReachableException("Access denied to the requested resource.");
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
    }

    public List<PayReqResponse> allCustomerPayRequests(AllCustomerPayRequests request) {
        if (request == null ||
                request.getCustomerId() == null ||
                request.getPassword() == null || request.getPassword().isBlank() ||
                !request.getPassword().matches(passwordRegex)) {
            throw new BadRequestException("Wrong credentials. Please try again.");
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            CustomerCredentials credentials = session.find(CustomerCredentials.class, request.getCustomerId());
            if (credentials == null || !BCrypt.checkpw(request.getPassword(), credentials.getPassword())) {
                throw new BadRequestException("Wrong credentials. Please try again.");
            }
            List<PaymentRequest> payReqList =
                    payRequestDAO.allCustomerPayRequests(session, credentials.getCustomerId());

            List<PayReqResponse> responseList = new ArrayList<>();
            for (PaymentRequest pr : payReqList) {
                responseList.add(new PayReqResponse(
                        pr.getPayment().getPaymentId(), pr.getPayRequestId(), pr.getStatus(),
                        pr.getRecipient().getMerchantId(), pr.getSender().getCustomerId(), pr.getAmount(),
                        pr.getPaymentMethod(), pr.getCreatedAt(), pr.getExpirationDate()));
            }
            return responseList;
        }
    }

    public PayReqResponse completePayment(CompletedPaymentRequest request) {

        if (request == null ||
                request.getPayRequestId() == null || request.getSenderAccNumber() == null ||
                request.getRecipientAccNumber() == null || request.getAmount() == null ||
                request.getStatus() == null || request.getStatus().isEmpty() ||
                request.getBankTransactionId() == null) {
            throw new BadRequestException("Invalid request.");
        }

        if (!request.getStatus().equalsIgnoreCase("APPROVED") ||
                request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Invalid request.");
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            PaymentRequest payRequest = session.find(PaymentRequest.class, request.getPayRequestId());
            if (payRequest == null || payRequest.getStatus().equalsIgnoreCase("EXPIRED") ||
                    payRequest.getStatus().equalsIgnoreCase("PAID")) {
                throw new BadRequestException("Invalid request.");
            }
            Payment payment = payRequest.getPayment();
            if (payment == null ||
                    request.getAmount().compareTo(payRequest.getAmount()) != 0 ||
                    !request.getRecipientAccNumber().equals
                            (Long.valueOf(payRequest.getRecipient().getAccountNumber()))) {
                throw new BadRequestException("Invalid request.");
            }
            Transaction transaction = session.beginTransaction();

            try {
                List<PaymentRequest> payRequestList =
                        payRequestDAO.findPaymentRequestsPerPayment(session, payment.getPaymentId());

                for (PaymentRequest pr : payRequestList) {
                    pr.setStatus("EXPIRED");
                }
                session.flush();
                payRequest.setStatus("PAID");
                payment.setStatus("APPROVED");
                if (payment.getCompletedAt() != null) {
                    throw new BadRequestException("Invalid request.");
                }
                payment.setCompletedAt(request.getCompletedAt());
                session.flush();
                MerchantAccount merchantAcc = session.find(
                        MerchantAccount.class, payRequest.getRecipient().getMerchantId());
                merchantAcc.setPendingBalance(merchantAcc.getPendingBalance().subtract(payRequest.getAmount()));
                merchantAcc.setAvailableBalance(merchantAcc.getAvailableBalance().add(payRequest.getAmount()));
                FinancialLedger ledger = new FinancialLedger(
                        request.getBankTransactionId(), payRequest.getRecipient(),
                        "CREDIT", payRequest.getAmount(), payment);
                ledgerDAO.persistFinanceTransaction(session, ledger);
                transaction.commit();

                PayReqResponse paymentResponse = new PayReqResponse(
                        payment.getPaymentId(), payRequest.getPayRequestId(), payment.getStatus(),
                        payRequest.getRecipient().getMerchantId(), payRequest.getSender().getCustomerId(),
                        payRequest.getAmount(), payRequest.getPaymentMethod(), payRequest.getCreatedAt(),
                        null);
                paymentResponse.setCompletedAt(payment.getCompletedAt());
                return paymentResponse;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    public WithdrawResponse balanceWithdraw(WithdrawRequest request) {
        if ((request == null) ||
                (request.getMerchantId() == null) || (request.getPassword() == null) || (request.getAmount() == null) ||
                (request.getPassword().isBlank()) || (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) ||
                (!request.getPassword().matches(passwordRegex))) {
            throw new BadRequestException("Invalid request.");
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            MerchantCredentials credentials = session.find(MerchantCredentials.class, request.getMerchantId());
            if (credentials == null) {
                throw new ResourceNotFoundException("Invalid request.");
            }
            if (!BCrypt.checkpw(request.getPassword(), credentials.getPassword())) {
                throw new ResourceNotReachableException("Wrong credentials. Please try again.");
            }
            MerchantAccount merchantAcc = session.find(MerchantAccount.class, credentials.getMerchantId());
            Transaction transaction = session.beginTransaction();
            try {
                Withdrawn withdraw = new Withdrawn(
                        "PROCESSING", merchantAcc.getMerchant(),
                        merchantAcc.getMerchant().getAccountNumber(), request.getAmount());
                session.persist(withdraw);
                transaction.commit();
                transaction = session.beginTransaction();
                if (merchantAcc.getAvailableBalance().compareTo(request.getAmount()) < 0) {
                    withdraw.setStatus("FAILED");
                    transaction.commit();
                    throw new InsufficientBalanceException("Insufficient balance.");
                }
                merchantAcc.setAvailableBalance(merchantAcc.getAvailableBalance().subtract(request.getAmount()));
                withdraw.setStatus("APPROVED");
                withdraw.setCompletedAt(LocalDateTime.now());
                Long bankTransactionId = 100000003L; // SIMULATING FROM BANKING_SYSTEM...
                FinancialLedger ledger = new FinancialLedger(
                        bankTransactionId, merchantAcc.getMerchant(),
                        "DEBIT", request.getAmount(), withdraw);
                session.persist(ledger);
                WithdrawResponse response = new WithdrawResponse(
                        withdraw.getWithdrawnId(), bankTransactionId, request.getAmount(),
                        merchantAcc.getMerchant().getMerchantId(),
                        Long.valueOf(merchantAcc.getMerchant().getAccountNumber()),
                        "PAID", withdraw.getCreatedAt(),
                        withdraw.getCompletedAt());
                transaction.commit();
                return response;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

}
