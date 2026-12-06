package org.example.DAOs;

import org.example.Entities.Payment;
import org.springframework.stereotype.Repository;
import jakarta.annotation.PostConstruct;
import org.hibernate.Session;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class PaymentDAO {

    @PostConstruct
    public void initialize() {
        System.out.println("PaymentDAO has been initialized successfully");
    }

    public void persistPayment(Session session, Payment payment) {
        session.persist(payment);
    }

    public Payment findPayment(Session session, Long paymentId) {
        return session.find(Payment.class, paymentId);
    }

    public List<Payment> allCustomerPayments(Session session, Long senderId) {
        return session.createQuery("""
                        SELECT DISTINCT p
                        FROM Payment p
                        JOIN p.paymentRequests r
                        ON r.sender.customerId = :senderId
                        """, Payment.class)
                .setParameter("senderId", senderId)
                .getResultList();
    }

    public List<Payment> customerPaymentsByStatus(Session session, Long senderId, String status) {
        return session.createQuery("""
                        SELECT DISTINCT p
                        FROM Payment p 
                        JOIN p.paymentRequests r 
                        ON r.sender.customerId = :customerId
                        WHERE p.status = :status
                        """, Payment.class)
                .setParameter("customerId", senderId)
                .setParameter("status", status)
                .getResultList();
    }

    public List<Payment> customerPaymentsByDate(Session session, Long senderId, LocalDate date) {
        return session.createQuery("""
                        SELECT DISTINCT p
                        FROM Payment p 
                        JOIN p.paymentRequests r 
                        ON r.sender.customerId = :customerId
                        WHERE DATE(p.createdAt) = :date
                        """, Payment.class)
                .setParameter("customerId", senderId)
                .setParameter("date", date)
                .getResultList();
    }

    /*
    public List<Payment> allCustomerPayments(Session session, String senderId) {
    return session.createNativeQuery("""
                    SELECT DISTINCT p.*
                    FROM payment_system.payments p
                    JOIN payment_system.payment_requests r
                    ON p.payment_id = r.payment_id
                    WHERE r.sender_id = :sender
                    """, Payment.class)
            .setParameter("sender", senderId)
            .getResultList();
    }
     */

    public List<Payment> allMerchantReceivedPayments(Session session, Long merchantId) {
        return session.createNativeQuery("""
                        SELECT DISTINCT p.*
                        FROM payment_system.payments p
                        JOIN payment_system.payment_requests r
                        ON p.payment_id = r.payment_id
                        WHERE r.recipient_id = :merchantId
                        """, Payment.class)
                .setParameter("merchantId", merchantId)
                .getResultList();
    }

    public List<Payment> merchantPaymentsByDate(Session session, Long merchantId, LocalDate date) {
        return session.createNativeQuery("""
                        SELECT DISTINCT p.*
                        FROM payment_system.payments p
                        JOIN payment_system.payment_requests r
                        ON p.payment_id = r.payment_id
                        WHERE r.recipient_id = :merchantId
                        AND DATE(p.created_at) = :date
                        """, Payment.class)
                .setParameter("merchantId", merchantId)
                .setParameter("date", date)
                .getResultList();
    }

    public List<Payment> merchantPaymentByStatus(Session session, Long merchantId, String status) {
        return session.createQuery("""
                        SELECT DISTINCT p
                        FROM Payment p
                        JOIN PaymentRequest r
                        ON p.paymentId = r.payment.paymentId
                        WHERE r.recipient.merchantId = :merchantId
                        AND p.status = :status
                        """, Payment.class)
                .setParameter("merchantId", merchantId)
                .setParameter("status", status)
                .getResultList();
    }

    public long countAllPayments(Session session) {
        return session.createQuery("""
                        SELECT COUNT(p)
                        FROM Payment p
                        """, Long.class)
                .getSingleResult();
    }

    public long countPaymentsByStatus(Session session, String status) {
        return session.createQuery("""
                        SELECT COUNT(p)
                        FROM Payment p
                        WHERE status = :status
                        """, Long.class)
                .getSingleResult();
    }

    public BigDecimal sumCompletedPayments(Session session) {
        return session.createQuery("""
                        SELECT SUM(r.amount)
                        FROM Payment p
                        JOIN PaymentRequest r
                        ON p.paymentId = r.payment.paymentId
                        WHERE r.status = :rstatus
                        AND p.status = :pstatus
                        """, BigDecimal.class)
                .setParameter("rstatus", "PAID")
                .setParameter("pstatus", "APPROVED")
                .getSingleResultOrNull();
    }

    public BigDecimal avgCompletedPayments(Session session) {
        return session.createQuery("""
                        SELECT AVG(r.amount)
                        FROM Payment p
                        JOIN PaymentRequest r
                        ON p.paymentId = r.payment.paymentId
                        WHERE r.status = :rstatus
                        AND p.status = :pstatus
                        """, BigDecimal.class)
                .setParameter("rstatus", "PAID")
                .setParameter("pstatus", "APPROVED")
                .getSingleResultOrNull();
    }

    public BigDecimal sumPendingPayments(Session session) {
        return session.createQuery("""
                        SELECT SUM(r.amount)
                        FROM Payment p
                        JOIN PaymentRequest r
                        ON p.paymentId = r.payment.paymentId
                        WHERE p.status = :pstatus
                        AND r.status = :rstatus
                        AND r.payRequestId = (
                            SELECT MAX(r2.payRequestId)
                            FROM PaymentRequest r2
                            WHERE r2.payment = p
                            AND r2.status = :rstatus
                            )
                        """, BigDecimal.class)
                .setParameter("pstatus", "PENDING")
                .setParameter("rstatus", "PENDING")
                .getSingleResultOrNull();
    }

    public BigDecimal avgPendingPayments(Session session) {
        return session.createQuery("""
                        SELECT AVG(r.amount)
                        FROM Payment p
                        JOIN PaymentRequest r
                        ON p.paymentId = r.payment.paymentId
                        WHERE p.status = :pstatus
                        AND r.status = :rstatus
                        AND r.payRequestId = (
                            SELECT MAX(r2.payRequestId)
                            FROM PaymentRequest r2
                            WHERE r2.payment = p
                            AND r2.status = :rstatus
                            )
                        """, BigDecimal.class)
                .setParameter("pstatus", "PENDING")
                .setParameter("rstatus", "PENDING")
                .getSingleResultOrNull();
    }

    public BigDecimal sumFailedPayments(Session session) {
        return session.createQuery("""
                        SELECT SUM(r.amount)
                        FROM Payment p
                        JOIN PaymentRequest r
                        on p.paymentId = r.payment.paymentId
                        WHERE p.status = :pstatus
                        AND r.status = :rstatus
                        AND r.payRequestId = (
                            SELECT MAX(r2.payRequestId)
                            FROM PaymentRequest r2
                            WHERE r2.payment = p
                            AND r2.status = :rstatus)
                        """, BigDecimal.class)
                .setParameter("pstatus", "FAILED")
                .setParameter("rstatus", "EXPIRED")
                .getSingleResultOrNull();
    }

    public BigDecimal avgFailedPayments(Session session) {
        return session.createQuery("""
                        SELECT AVG(r.amount)
                        FROM Payment p
                        JOIN p.paymentRequests r
                        WHERE p.status = :pstatus
                        AND r.status = :rstatus
                        AND r.payRequestId = (
                            SELECT MAX(r2.payRequestId)
                            FROM PaymentRequest r2
                            WHERE r2.payment = p
                            AND r2.status = :rstatus)
                        """, BigDecimal.class)
                .setParameter("pstatus", "FAILED")
                .setParameter("rstatus", "EXPIRED")
                .getSingleResultOrNull();
    }

    public List<Object[]> paymentPercentageByStatus(Session session) {
        return session.createNativeQuery("""
                        SELECT
                            status,
                            COUNT(*) * 100 / SUM(COUNT(*)) OVER () as percentage
                        FROM payment_system.payments
                        GROUP BY status
                        """, Object[].class)
                .getResultList();
    }









}
