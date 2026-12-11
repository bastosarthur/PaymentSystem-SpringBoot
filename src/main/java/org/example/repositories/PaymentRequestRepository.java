package org.example.repositories;

import org.example.entities.PaymentRequest;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PaymentRequestRepository extends JpaRepository<PaymentRequest, Long> {

    @Query("""
            SELECT r
            FROM PaymentRequest r
            WHERE r.payment.paymentId = :paymentId
            ORDER BY r.payRequestId DESC
            """)
    List<PaymentRequest> allPaymentRequestsPerPayment(@Param("paymentId") Long paymentId);

    @Query("""
            SELECT r
            FROM PaymentRequest r
            WHERE r.sender.customerId = :customerId
            ORDER BY r.payRequestId DESC
            """)
    List<PaymentRequest> allCustomerPayRequests(@Param("customerId") Long customerId);

    @Query("""
            SELECT r
            FROM PaymentRequest r
            WHERE r.sender.customerId = :customerId
            AND r.status = :status
            ORDER BY r.payRequestId DESC
            """)
    List<PaymentRequest> customerPayRequestByStatus
            (@Param("customerId") Long customerId, @Param("status") String status);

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
