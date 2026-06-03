package com.payment.orchestration.risk.repository;

import com.payment.orchestration.risk.entity.BlockedEmail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface BlockedEmailRepository extends JpaRepository<BlockedEmail, UUID> {

    @Query("""
            SELECT COUNT(b) > 0 FROM BlockedEmail b
            WHERE LOWER(b.email) = LOWER(:email)
              AND (b.shopId IS NULL OR b.shopId = :shopId)
            """)
    boolean isBlocked(@Param("email") String email, @Param("shopId") UUID shopId);
}
