package com.payment.orchestration.payment.repository;

import com.payment.orchestration.payment.entity.CheckoutSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CheckoutSessionRepository extends JpaRepository<CheckoutSession, UUID> {

    @Query("SELECT s FROM CheckoutSession s JOIN FETCH s.payment WHERE s.token = :token")
    Optional<CheckoutSession> findByToken(@Param("token") String token);

    Optional<CheckoutSession> findByPaymentId(UUID paymentId);

    @Query("""
            SELECT s FROM CheckoutSession s
            JOIN FETCH s.payment
            WHERE s.status = com.payment.orchestration.payment.enums.CheckoutSessionStatus.ACTIVE
              AND s.expiresAt <= :now
            """)
    List<CheckoutSession> findExpired(@Param("now") LocalDateTime now);

    @Modifying
    @Query("""
            DELETE FROM CheckoutSession s
            WHERE s.createdAt < :cutoff
              AND s.status <> com.payment.orchestration.payment.enums.CheckoutSessionStatus.ACTIVE
            """)
    int deleteArchivedOlderThan(@Param("cutoff") LocalDateTime cutoff);
}
