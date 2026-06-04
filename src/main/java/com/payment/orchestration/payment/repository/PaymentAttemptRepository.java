package com.payment.orchestration.payment.repository;

import com.payment.orchestration.payment.entity.PaymentAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface PaymentAttemptRepository extends JpaRepository<PaymentAttempt, UUID> {

    List<PaymentAttempt> findByPaymentIdOrderByAttemptNumberAsc(UUID paymentId);

    java.util.Optional<PaymentAttempt> findTopByPaymentIdOrderByAttemptNumberDesc(UUID paymentId);

    @Modifying
    @Query("""
            UPDATE PaymentAttempt a
            SET a.rawResponse = NULL, a.rawRequest = NULL
            WHERE a.createdAt < :cutoff
              AND (a.rawResponse IS NOT NULL OR a.rawRequest IS NOT NULL)
            """)
    int clearRawDataOlderThan(@Param("cutoff") java.time.LocalDateTime cutoff);

    int countByPaymentId(UUID paymentId);

    @Query("""
            SELECT a FROM PaymentAttempt a
            JOIN FETCH a.payment p
            JOIN FETCH p.shop
            JOIN FETCH a.terminal t
            JOIN FETCH t.provider
            WHERE a.providerPaymentRef = :ref
            """)
    java.util.Optional<PaymentAttempt> findByProviderPaymentRefWithPayment(@Param("ref") String ref);

    @Query("""
            SELECT a FROM PaymentAttempt a
            WHERE a.status = com.payment.orchestration.payment.enums.PaymentAttemptStatus.PROCESSING
              AND a.startedAt <= :cutoff
            """)
    java.util.List<PaymentAttempt> findStuckProcessing(@Param("cutoff") java.time.LocalDateTime cutoff);

    @Query("""
            SELECT a FROM PaymentAttempt a
            WHERE a.providerCode = :providerCode
              AND a.status = com.payment.orchestration.payment.enums.PaymentAttemptStatus.SUCCEEDED
              AND a.createdAt >= :from
              AND a.createdAt <= :to
              AND a.providerPaymentRef IS NOT NULL
            """)
    java.util.List<PaymentAttempt> findSucceededByProviderCodeInPeriod(
            @Param("providerCode") String providerCode,
            @Param("from") java.time.LocalDateTime from,
            @Param("to") java.time.LocalDateTime to);

    @Query("""
            SELECT a FROM PaymentAttempt a
            JOIN FETCH a.connector c
            JOIN FETCH a.terminal t
            JOIN FETCH t.provider
            WHERE a.payment.id = :paymentId
              AND a.status = com.payment.orchestration.payment.enums.PaymentAttemptStatus.SUCCEEDED
            ORDER BY a.attemptNumber DESC
            """)
    java.util.List<PaymentAttempt> findSucceededByPaymentId(@Param("paymentId") java.util.UUID paymentId);
}
