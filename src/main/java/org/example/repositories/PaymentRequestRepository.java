package org.example.repositories;

import jakarta.persistence.LockModeType;
import org.example.dto.projections.PaymentRequestSummary;
import org.example.dto.projections.StatusPercentage;
import org.example.entities.PaymentRequest;
import org.example.enums.PayRequestStatus;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRequestRepository extends JpaRepository<PaymentRequest, Long> {

    // For PaymentQueryService.allPayRequestsPerPayment()
    @Query("""
            SELECT
                r.payment.paymentId AS paymentId,
                r.payRequestId AS payRequestId,
                r.recipient.merchantId AS merchantId,
                r.sender.customerId AS customerId,
                r.status AS status,
                r.amount AS amount,
                r.paymentMethod AS paymentMethod,
                r.createdAt AS createdAt,
                r.payment.completedAt AS completedAt,
                r.expirationDate AS expirationDate
            FROM PaymentRequest r
            WHERE r.payment.paymentId = :paymentId
            ORDER BY r.payRequestId DESC
            """)
    List<PaymentRequestSummary> allPaymentRequestsPerPayment(@Param("paymentId") Long paymentId);

    // For new PaymentService.completePayment()
    @Query("""
            SELECT r
            FROM PaymentRequest r
            WHERE r.payment.paymentId = :paymentId
            """)
    List<PaymentRequest> paymentRequestsForSinglePayment(@Param("paymentId") Long paymentId);

    @Query("""
            SELECT
                r.payment.paymentId AS paymentId,
                r.payRequestId AS payRequestId,
                r.recipient.merchantId AS merchantId,
                r.sender.customerId AS customerId,
                r.status AS status,
                r.amount AS amount,
                r.paymentMethod AS paymentMethod,
                r.createdAt AS createdAt,
                r.payment.completedAt AS completedAt,
                r.expirationDate AS expirationDate
            FROM PaymentRequest r
            WHERE r.sender.customerId = :customerId
            ORDER BY r.payRequestId DESC
            """)
    List<PaymentRequestSummary> allCustomerPayRequests(@Param("customerId") Long customerId);

    @Query("""
            SELECT
                r.payment.paymentId AS paymentId,
                r.payRequestId AS payRequestId,
                r.recipient.merchantId AS merchantId,
                r.sender.customerId AS customerId,
                r.status AS status,
                r.amount AS amount,
                r.paymentMethod AS paymentMethod,
                r.createdAt AS createdAt,
                r.payment.completedAt AS completedAt,
                r.expirationDate AS expirationDate
            FROM PaymentRequest r
            WHERE r.sender.customerId = :customerId
            AND r.status = :status
            ORDER BY r.payRequestId DESC
            """)
    List<PaymentRequestSummary> customerPayRequestsByStatus
            (@Param("customerId") Long customerId, @Param("status") PayRequestStatus status);

    @Query("""
            SELECT
                r.payment.paymentId AS paymentId,
                r.payRequestId AS payRequestId,
                r.recipient.merchantId AS merchantId,
                r.sender.customerId AS customerId,
                r.status AS status,
                r.amount AS amount,
                r.paymentMethod AS paymentMethod,
                r.createdAt AS createdAt,
                r.payment.completedAt AS completedAt,
                r.expirationDate AS expirationDate
            FROM PaymentRequest r
            WHERE r.sender.customerId = :customerId
            AND DATE(r.createdAt) = :date
            ORDER BY r.payRequestId DESC
            """)
    List<PaymentRequestSummary> customerPayRequestsByDate
            (@Param("customerId") Long customerId, @Param("date") LocalDate date);

    @Query("""
            SELECT
                r.payment.paymentId AS paymentId,
                r.payRequestId AS payRequestId,
                r.recipient.merchantId AS merchantId,
                r.sender.customerId AS customerId,
                r.status AS status,
                r.amount AS amount,
                r.paymentMethod AS paymentMethod,
                r.createdAt AS createdAt,
                r.payment.completedAt AS completedAt,
                r.expirationDate AS expirationDate
            FROM PaymentRequest r
            WHERE r.recipient.merchantId = :merchantId
            ORDER BY r.payRequestId DESC
            """)
    List<PaymentRequestSummary> allMerchantPayRequests(@Param("merchantId") Long merchantId);

    @Query("""
            SELECT
                r.payment.paymentId AS paymentId,
                r.payRequestId AS payRequestId,
                r.recipient.merchantId AS merchantId,
                r.sender.customerId AS customerId,
                r.status AS status,
                r.amount AS amount,
                r.paymentMethod AS paymentMethod,
                r.createdAt AS createdAt,
                r.payment.completedAt AS completedAt,
                r.expirationDate AS expirationDate
            FROM PaymentRequest r
            WHERE r.recipient.merchantId = :merchantId
            AND r.status = :status
            ORDER BY r.payRequestId DESC
            """)
    List<PaymentRequestSummary> merchantPayRequestsByStatus
            (@Param("merchantId") Long merchantId, @Param("status") PayRequestStatus status);


    @Query("""
            SELECT
                r.payment.paymentId AS paymentId,
                r.payRequestId AS payRequestId,
                r.recipient.merchantId AS merchantId,
                r.sender.customerId AS customerId,
                r.status AS status,
                r.amount AS amount,
                r.paymentMethod AS paymentMethod,
                r.createdAt AS createdAt,
                r.payment.completedAt AS completedAt,
                r.expirationDate AS expirationDate
            FROM PaymentRequest r
            WHERE r.recipient.merchantId = :merchantId
            AND DATE(r.createdAt) = :date
            ORDER BY r.createdAt DESC
            """)
    List<PaymentRequestSummary> merchantPayRequestsByDate
            (@Param("merchantId") Long merchantId, @Param("date") LocalDate date);

    @Query(value = """
            SELECT r.status AS status,
            ROUND((count(*) * 100.0 / SUM(COUNT(*)) OVER ()), 2) AS percentage
            FROM payment_system.payment_requests r
            GROUP BY status
            """, nativeQuery = true)
    List<StatusPercentage> payRequestsPercentageByStatus();

    @Query("""
            SELECT r
            FROM PaymentRequest r
            WHERE r.payment.paymentId = :paymentId
            LIMIT 1
            """)
    Optional<PaymentRequest> findSinglePaymentRequest(@Param("paymentId") Long paymentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM PaymentRequest r WHERE r.payRequestId = :payRequestId")
    Optional<PaymentRequest> findByIdForUpdate(@Param("payRequestId") Long payRequestId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM PaymentRequest r WHERE r.externalReference = :externalReference")
    Optional<PaymentRequest> findByExternalReferenceForUpdate(@Param("externalReference") UUID externalReference);

}
