package com.payment.orchestration.risk.repository;

import com.payment.orchestration.risk.entity.VelocityLimit;
import com.payment.orchestration.risk.enums.VelocityDimension;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface VelocityLimitRepository extends JpaRepository<VelocityLimit, UUID> {

    @Query("""
            SELECT v FROM VelocityLimit v
            WHERE v.isActive = true
              AND v.dimension = :dimension
              AND (v.shopId IS NULL OR v.shopId = :shopId)
            ORDER BY v.maxAttempts ASC
            """)
    List<VelocityLimit> findActive(@Param("dimension") VelocityDimension dimension,
                                    @Param("shopId") UUID shopId);
}
