package org.example.services;

import org.example.dto.requests.*;
import org.example.dto.responses.*;
import org.example.enums.LedgerType;
import org.example.enums.PayRequestStatus;
import org.example.enums.PaymentStatus;
import org.example.enums.WithdrawStatus;
import org.example.repositories.*;
import org.example.exceptions.*;
import org.example.entities.*;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRep;
    private final MerchantRepository merchantRep;
    private final MerchantAccountRepository merchantAccRep;
    private final MerchantCredentialsRepository merchantCredRep;
    private final CustomerRepository customerRep;
    private final PaymentRequestRepository payRequestRep;
    private final FinancialLedgerRepository ledgerRep;
    private final WithdrawnRepository withdrawnRep;

    public PaymentService(PaymentRepository paymentRep, MerchantRepository merchantRep,
                          WithdrawnRepository withdrawnRep, CustomerRepository customerRep,
                          PaymentRequestRepository payRequestRep, FinancialLedgerRepository ledgerRep,
                          MerchantAccountRepository merchantAccRep, MerchantCredentialsRepository merchantCredRep) {
        this.paymentRep = paymentRep;
        this.merchantRep = merchantRep;
        this.withdrawnRep = withdrawnRep;
        this.customerRep = customerRep;
        this.payRequestRep = payRequestRep;
        this.ledgerRep = ledgerRep;
        this.merchantAccRep = merchantAccRep;
        this.merchantCredRep = merchantCredRep;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("PaymentService has been initialized successfully");
    }

    @Transactional
    public PaymentResponse createPayment(NewPayment request) {

        Merchant tryMerchant = merchantRep.findById(request.getRecipientId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.MERCHANT_NOT_FOUND));
        Customer tryCustomer = customerRep.findById(request.getPayerId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.CUSTOMER_NOT_FOUND));


        Payment payment = new Payment(tryCustomer, tryMerchant, request.getAmount());
        paymentRep.save(payment);
        PaymentRequest payRequest = new PaymentRequest(
                payment, tryMerchant, tryCustomer, request.getAmount(), request.getPaymentMethod());
        payment.addPaymentRequest(payRequest);
        payRequestRep.save(payRequest);

        MerchantAccount merchantAcc = merchantAccRep.findByIdForUpdate(request.getRecipientId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.MERCHANT_ACCOUNT_NOT_FOUND));

        merchantAcc.setPendingBalance(merchantAcc.getPendingBalance().add(payment.getAmount()));

        PayReqResponse payReq = new PayReqResponse(
                payment.getPaymentId(), payRequest.getPayRequestId(), payRequest.getStatus(),
                tryMerchant.getMerchantId(), tryCustomer.getCustomerId(),
                payment.getAmount(), payRequest.getPaymentMethod(), payRequest.getCreatedAt(),
                payRequest.getExpirationDate());
        return new PaymentResponse(
                payment.getPaymentId(), tryCustomer.getCustomerId(), tryMerchant.getMerchantId(),
                payment.getAmount(), payment.getStatus(), payment.getCreatedAt(), payReq);

    }

    @Transactional
    public PayReqResponse newPayRequestForPayment(NewPayReqForExistingPayment request) {

        Payment payment = paymentRep.findById(request.getPaymentId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.PAYMENT_NOT_FOUND));

        if (payment.getStatus().equals(PaymentStatus.APPROVED) ||
                payment.getStatus().equals(PaymentStatus.FAILED)) {
            throw new InvalidPaymentStateException();
        }
        PaymentRequest oldPayRequest = payRequestRep.findSinglePaymentRequest(payment.getPaymentId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.PAYMENT_REQUEST_NOT_FOUND));
        if (!oldPayRequest.getRecipient().getMerchantId().equals(request.getMerchantId())) {
            throw new ResourceNotReachableException();
        }
        PaymentRequest newPayRequest = new PaymentRequest(
                payment, oldPayRequest.getRecipient(), oldPayRequest.getSender(), oldPayRequest.getAmount(),
                request.getPaymentMethod());
        newPayRequest.setPayment(payment);

        payRequestRep.save(newPayRequest);
        payment.addPaymentRequest(newPayRequest);
        return new PayReqResponse(
                payment.getPaymentId(), newPayRequest.getPayRequestId(), newPayRequest.getStatus(),
                newPayRequest.getRecipient().getMerchantId(), newPayRequest.getSender().getCustomerId(),
                newPayRequest.getAmount(), newPayRequest.getPaymentMethod(), newPayRequest.getCreatedAt(),
                newPayRequest.getExpirationDate());
    }

    @Transactional
    public PayReqResponse completePayment(CompletedPaymentRequest request) {

        PaymentRequest payRequest = payRequestRep.findByIdForUpdate(request.getPayRequestId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.PAYMENT_REQUEST_NOT_FOUND));
        Payment payment = paymentRep.findByIdForUpdate(payRequest.getPayment().getPaymentId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.PAYMENT_NOT_FOUND));
        if (payRequest.getStatus().equals(PayRequestStatus.EXPIRED) ||
                payRequest.getStatus().equals(PayRequestStatus.PAID)) {
            throw new InvalidPaymentStateException
                    ("Error: can't complete payment for an EXPIRED or PAID payment request.");
        }
        if (!payment.getStatus().equals(PaymentStatus.PENDING) ||
                payment.getCompletedAt() != null) {
            throw new InvalidPaymentStateException();
        }
        MerchantAccount merchantAcc = merchantAccRep.findByIdForUpdate(payRequest.getRecipient().getMerchantId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.MERCHANT_ACCOUNT_NOT_FOUND));
        if (request.getAmount().compareTo(payRequest.getAmount()) != 0 ||
                !request.getRecipientAccNumber().
                        equals(payRequest.getRecipient().getAccountNumber())) {
            throw new BadRequestException("Error: invalid request.");
        }
        if (merchantAcc.getPendingBalance().compareTo(payRequest.getAmount()) < 0) {
            throw new InternalConflictException();
        }

        List<PaymentRequest> payRequestList =
                payRequestRep.paymentRequestsForSinglePayment(payment.getPaymentId());
        for (PaymentRequest pr : payRequestList) {
            pr.setStatus(PayRequestStatus.EXPIRED);
        }
        payRequest.setStatus(PayRequestStatus.PAID);
        payment.setStatus(PaymentStatus.APPROVED);
        payment.setCompletedAt(request.getCompletedAt());

        merchantAcc.setPendingBalance(merchantAcc.getPendingBalance().subtract(payRequest.getAmount()));
        merchantAcc.setAvailableBalance(merchantAcc.getAvailableBalance().add(payRequest.getAmount()));
        FinancialLedger ledger = new FinancialLedger(
                request.getBankTransactionId(), payRequest.getRecipient(),
                LedgerType.CREDIT, payRequest.getAmount(), payment);
        ledgerRep.save(ledger);

        PayReqResponse paymentResponse = new PayReqResponse(
                payment.getPaymentId(), payRequest.getPayRequestId(), payRequest.getStatus(),
                payRequest.getRecipient().getMerchantId(), payRequest.getSender().getCustomerId(),
                payRequest.getAmount(), payRequest.getPaymentMethod(), payRequest.getCreatedAt(),
                null);
        paymentResponse.setCompletedAt(payment.getCompletedAt());
        return paymentResponse;
    }

    @Transactional(noRollbackFor = InsufficientBalanceException.class)
    public WithdrawResponse balanceWithdraw(WithdrawRequest request) {

        MerchantCredentials credentials = merchantCredRep.findById(request.getMerchantId())
                .orElseThrow(InvalidCredentialsException::new);
        if (!BCrypt.checkpw(request.getPassword(), credentials.getPassword())) {
            throw new InvalidCredentialsException();
        }
        MerchantAccount merchantAcc = merchantAccRep.findByIdForUpdate(credentials.getMerchantId()).
                orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.MERCHANT_ACCOUNT_NOT_FOUND));

        Withdrawn withdraw = new Withdrawn(
                WithdrawStatus.PROCESSING, merchantAcc.getMerchant(),
                merchantAcc.getMerchant().getAccountNumber(), request.getAmount());
        withdrawnRep.save(withdraw);

        if (merchantAcc.getAvailableBalance().compareTo(request.getAmount()) < 0) {
            withdraw.setStatus(WithdrawStatus.FAILED);
            throw new InsufficientBalanceException();
        }
        merchantAcc.setAvailableBalance(merchantAcc.getAvailableBalance().subtract(withdraw.getAmount()));
        withdraw.setStatus(WithdrawStatus.APPROVED);
        withdraw.setCompletedAt(LocalDateTime.now());
        Long bankTransactionId = 100000007L; // SIMULATING FROM BANKING_SYSTEM...
        FinancialLedger ledger = new FinancialLedger(
                bankTransactionId, merchantAcc.getMerchant(),
                LedgerType.DEBIT, request.getAmount(), withdraw);
        ledgerRep.save(ledger);
         return new WithdrawResponse(
                withdraw.getWithdrawnId(), bankTransactionId, request.getAmount(),
                merchantAcc.getMerchant().getMerchantId(),
                Long.valueOf(merchantAcc.getMerchant().getAccountNumber()),
                withdraw.getStatus(), withdraw.getCreatedAt(),
                withdraw.getCompletedAt());
    }

}
