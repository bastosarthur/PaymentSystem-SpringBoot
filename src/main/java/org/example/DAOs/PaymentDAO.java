package org.example.DAOs;

import org.example.Entities.Payment;
import org.springframework.stereotype.Repository;
import jakarta.annotation.PostConstruct;
import org.hibernate.Session;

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

    public Payment findPayment(Session session, int paymentId) {
        return session.find(Payment.class, paymentId);
    }

    public List<Payment> allCustomerPayments(Session session, String senderId) {
        return session.createQuery("""
                        SELECT DISTINCT p
                        FROM Payment p
                        JOIN p.paymentRequests r
                        ON r.sender.id = :sender
                        """, Payment.class)
                .setParameter("sender", senderId)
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

    public List<Payment> allMerchantReceivedPayments(Session session, String cnpj) {
        return session.createNativeQuery("""
                        SELECT DISTINCT p.*
                        FROM payment_system.payments p
                        JOIN payment_system.payment_requests r
                        ON p.payment_id = r.payment_id
                        WHERE r.recipient_cnpj = :cnpj
                        """, Payment.class)
                .setParameter("cnpj", cnpj)
                .getResultList();
    }










}
