package org.example.DAOs;

import org.example.Entities.PaymentRequest;
import org.hibernate.Session;
import org.springframework.stereotype.Repository;
import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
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
                        """, PaymentRequest.class)
                .setParameter("paymentId", paymentId)
                .getResultList();
    }

    public List<PaymentRequest> allCustomerPayRequests(Session session, String id) {
        return session.createNativeQuery("""
                        SELECT DISTINCT pr.*
                        FROM payment_system.payment_requests pr
                        WHERE payment_system.payment_requests.sender_id = :id
                        """, PaymentRequest.class)
                .setParameter("id", id)
                .getResultList();
    }
}
