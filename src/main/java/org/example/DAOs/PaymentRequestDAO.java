package org.example.DAOs;

import org.example.Entities.PaymentRequest;
import org.hibernate.Session;
import org.springframework.stereotype.Repository;
import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public class PaymentRequestDAO {

    @PostConstruct
    public void initialize() {
        System.out.println("PaymentRequestDAO has been initialized successfully");
    }

    public void persistPaymentRequest(Session session, PaymentRequest request) {
        session.persist(request);
    }

    public PaymentRequest findPaymentRequest(Session session, Long requestId) {
        return session.find(PaymentRequest.class, requestId);
    }

    public List<PaymentRequest> findPaymentRequestsPerPayment(Session session, Long paymentId) {
        return session.createQuery("""
                        FROM PaymentRequest
                        WHERE payment.paymentId = :paymentId
                        ORDER BY payRequestId DESC
                        """, PaymentRequest.class)
                .setParameter("paymentId", paymentId)
                .getResultList();
    }

    public List<PaymentRequest> allCustomerPayRequests(Session session, Long id) {
        return session.createNativeQuery("""
                        SELECT DISTINCT pr.*
                        FROM payment_system.payment_requests pr
                        WHERE pr.sender_id = :id
                        ORDER BY pay_request_id DESC
                        """, PaymentRequest.class)
                .setParameter("id", id)
                .getResultList();
    }

    public List<PaymentRequest> customerPayRequestByStatus(Session session, Long id, String status) {
        return session.createQuery("""
                        FROM PaymentRequest
                        WHERE sender.id = :id
                        AND status = :status
                        ORDER BY payRequestId DESC
                        """, PaymentRequest.class)
                .setParameter("id", id)
                .setParameter("status", status)
                .getResultList();
    }

    public List<PaymentRequest> customerPayRequestByDate(Session session, Long id, LocalDate date) {
        return session.createQuery("""
                        FROM PaymentRequest r
                        WHERE sender.id = :id 
                        AND DATE(r.createdAt) = :date
                        ORDER BY payRequestId DESC
                        """, PaymentRequest.class)
                .setParameter("id", id)
                .setParameter("date", date)
                .getResultList();

    }

    public List<PaymentRequest> allMerchantPayRequests(Session session, Long merchantId) {
        return session.createQuery("""
                        FROM PaymentRequest
                        WHERE recipient.merchantId = :merchantId
                        ORDER BY payRequestId DESC
                        """, PaymentRequest.class)
                .setParameter("merchantId", merchantId)
                .getResultList();
    }

    public List<PaymentRequest> merchantPayRequestsByStatus(Session session, Long merchantId, String status) {
        return session.createQuery("""
                        FROM PaymentRequest
                        WHERE recipient.merchantId = :merchantId
                        AND status = :status
                        ORDER BY payRequestId DESC
                        """, PaymentRequest.class)
                .setParameter("merchantId", merchantId)
                .setParameter("status", status)
                .getResultList();
    }

    public List<PaymentRequest> merchantPayRequestByDate(Session session, Long merchantId, LocalDate date) {
        return session.createQuery("""
                        FROM PaymentRequest
                        WHERE recipient.merchantId = :merchantId
                        AND DATE(createdAt) = :date
                        ORDER BY createdAt DESC
                        """, PaymentRequest.class)
                .setParameter("merchantId", merchantId)
                .setParameter("date", date)
                .getResultList();
    }

    public List<Object[]> payRequestPercentByStatus(Session session) {
        return session.createNativeQuery("""
                        SELECT
                            status,
                            COUNT(*) * 100.0 / SUM(COUNT(*)) OVER () AS percentage
                        FROM payment_system.payment_requests
                        GROUP BY status
                        """, Object[].class)
                .getResultList();
    }

    public PaymentRequest findSinglePayRequest(Session session, Long paymentId) {
        return session.createQuery("""
                        SELECT pr
                        FROM PaymentRequest pr
                        WHERE pr.payment.paymentId = :paymentId
                        """, PaymentRequest.class)
                .setParameter("paymentId", paymentId)
                .setMaxResults(1)
                .uniqueResult();
    }





}
