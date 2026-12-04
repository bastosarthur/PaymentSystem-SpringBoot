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

    public PaymentRequest findPaymentRequest(Session session, int requestId) {
        return session.find(PaymentRequest.class, requestId);
    }

    public List<PaymentRequest> findPaymentRequestPerPayment(Session session, int paymentId) {
        return session.createQuery("""
                        FROM PaymentRequest
                        WHERE payment.paymentId = :paymentId
                        ORDER BY payRequestId DESC
                        """, PaymentRequest.class)
                .setParameter("paymentId", paymentId)
                .getResultList();
    }

    public List<PaymentRequest> allCustomerPayRequests(Session session, String id) {
        return session.createNativeQuery("""
                        SELECT DISTINCT pr.*
                        FROM payment_system.payment_requests pr
                        WHERE payment_system.payment_requests.sender_id = :id
                        ORDER BY created_at DESC
                        """, PaymentRequest.class)
                .setParameter("id", id)
                .getResultList();
    }

    public List<PaymentRequest> customerPayRequestByStatus(Session session, String id, String status) {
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

    public List<PaymentRequest> customerPayRequestByDate(Session session, String id, LocalDate date) {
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

    public List<PaymentRequest> allMerchantPayRequests(Session session, String cnpj) {
        return session.createQuery("""
                        FROM PaymentRequest
                        WHERE recipient.cnpj = :cnpj
                        ORDER BY payRequestId DESC
                        """, PaymentRequest.class)
                .setParameter("cnpj", cnpj)
                .getResultList();
    }

    public List<PaymentRequest> merchantPayRequestsByStatus(Session session, String cnpj, String status) {
        return session.createQuery("""
                        FROM PaymentRequest
                        WHERE recipient.cnpj = :cnpj
                        AND status = :status
                        ORDER BY payRequestId DESC
                        """, PaymentRequest.class)
                .setParameter("cnpj", cnpj)
                .setParameter("status", status)
                .getResultList();
    }

    public List<PaymentRequest> merchantPayRequestByDate(Session session, String cnpj, LocalDate date) {
        return session.createQuery("""
                        FROM PaymentRequest
                        WHERE recipient.cnpj = :cnpj
                        AND DATE(createdAt) = :date
                        ORDER BY createdAt DESC
                        """, PaymentRequest.class)
                .setParameter("cnpj", cnpj)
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
}
