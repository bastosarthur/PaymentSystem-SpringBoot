package org.example.repositories;

import jakarta.persistence.LockModeType;
import org.example.dto.projections.PaymentSummary;
import org.example.dto.projections.StatusPercentage;
import org.example.dto.responses.PaymentResponse;
import org.example.entities.Payment;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Query("""
            SELECT
                p.paymentId AS paymentId,
                p.sender.customerId AS customerId,
                p.recipient.merchantId AS merchantId,
                p.amount AS amount,
                p.status AS status,
                p.createdAt AS createdAt,
                p.completedAt AS completedAt
            FROM Payment p
            WHERE p.sender.customerId = :customerId
            ORDER BY p.paymentId DESC
            """)
    List<PaymentSummary> allCustomerPayments(@Param("customerId") Long customerId);

    @Query("""
            SELECT new org.example.dto.responses.PaymentResponse(
                        p.paymentId,
                        p.sender.customerId,
                        p.recipient.merchantId,
                        p.amount,
                        p.status,
                        p.createdAt,
                        p.completedAt)
            FROM Payment p
            WHERE p.sender.customerId = :customerId
            AND p.status = :status
            ORDER BY p.paymentId DESC
            """)
    List<PaymentResponse> customerPaymentsByStatus(@Param("customerId") Long customerId, @Param("status") String status);

    @Query("""
            SELECT new org.example.dto.responses.PaymentResponse(
                        p.paymentId,
                        p.sender.customerId,
                        p.recipient.merchantId,
                        p.amount,
                        p.status,
                        p.createdAt,
                        p.completedAt)
            FROM Payment p
            WHERE p.sender.customerId = :customerId
            AND DATE(p.createdAt) = :date
            ORDER BY p.paymentId DESC
            """)
    List<PaymentResponse> customerPaymentsByDate(@Param("customerId") Long customerId, @Param("date") LocalDate date);

    @Query("""
            SELECT new org.example.dto.responses.PaymentResponse(
                        p.paymentId,
                        p.sender.customerId,
                        p.recipient.merchantId,
                        p.amount,
                        p.status,
                        p.createdAt,
                        p.completedAt)
            FROM Payment p
            WHERE p.recipient.merchantId = :merchantId
            AND p.status = 'APPROVED'
            ORDER BY p.paymentId DESC
            """)
    List<PaymentResponse> allMerchantReceivedPayments(@Param("merchantId") Long merchantId);

    @Query("""
            SELECT new org.example.dto.responses.PaymentResponse(
                        p.paymentId,
                        p.sender.customerId,
                        p.recipient.merchantId,
                        p.amount,
                        p.status,
                        p.createdAt,
                        p.completedAt)
            FROM Payment p
            WHERE p.recipient.merchantId = :merchantId
            AND DATE(p.createdAt) = :date
            ORDER BY p.paymentId DESC
            """)
    List<PaymentResponse> merchantPaymentsByDate(@Param("merchantId") Long merchantId, @Param("date") LocalDate date);

    @Query("""
            SELECT new org.example.dto.responses.PaymentResponse(
                        p.paymentId,
                        p.sender.customerId,
                        p.recipient.merchantId,
                        p.amount,
                        p.status,
                        p.createdAt,
                        p.completedAt)
            FROM Payment p
            WHERE p.recipient.merchantId = :merchantId
            AND p.status = :status
            ORDER BY p.paymentId DESC
            """)
    List<PaymentResponse> merchantPaymentsByStatus(@Param("merchantId") Long merchantId, @Param("status") String status);

    // COALESCE() deals with a possible nullPointerException and return 0, if there are no r.amount registered.
    @Query("""
            SELECT COALESCE(SUM(r.amount), 0)
            FROM Payment p
            JOIN p.paymentRequests r
            WHERE r.status = :rstatus
            AND p.status = :pstatus
            AND r.payRequestId = (
                        SELECT MAX(r2.payRequestId)
                        FROM PaymentRequest r2
                        WHERE r2.payment = p
                        AND r2.status = :rstatus)
            """)
    BigDecimal sumPaymentsByStatus(@Param("rstatus") String rstatus, @Param("pstatus") String pstatus);


    // Service needs to convert the return Double of this method into BigDecimal.valueOf()...
    @Query("""
            SELECT COALESCE(AVG(r.amount), 0)
            FROM Payment p
            JOIN p.paymentRequests r
            WHERE r.status = :rstatus
            AND p.status = :pstatus
            AND r.payRequestId = (
                        SELECT MAX(r2.payRequestId)
                        FROM PaymentRequest r2
                        WHERE r2.payment = p
                        AND r2.status = :rstatus)
            """)
    Double avgPaymentsByStatus(@Param("rstatus") String rstatus, @Param("pstatus") String pstatus);

    @Query(value = """
            SELECT p.status AS status,
            ROUND((count(*) * 100.0 / SUM(COUNT(*)) OVER ()), 2) AS percentage
            FROM payment_system.payments p
            GROUP BY status
            """, nativeQuery = true)
    List<StatusPercentage> paymentsPercentageByStatus();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Payment p WHERE p.paymentId = :paymentId")
    Optional<Payment> findByIdForUpdate(@Param("paymentId") Long paymentId);









}
