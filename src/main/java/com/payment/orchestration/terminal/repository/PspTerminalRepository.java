package com.payment.orchestration.terminal.repository;

import com.payment.orchestration.terminal.entity.PspTerminal;
import com.payment.orchestration.terminal.enums.PspTerminalStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface PspTerminalRepository extends JpaRepository<PspTerminal, UUID> {

    long countByStatus(PspTerminalStatus status);

    @Query("""
            SELECT t FROM PspTerminal t
            JOIN FETCH t.provider p
            JOIN FETCH p.businessEntity
            WHERE (:status IS NULL OR t.status = :status)
              AND LOWER(t.name) LIKE :search
            """)
    Page<PspTerminal> findAllWithFilters(@Param("status") PspTerminalStatus status,
                                         @Param("search") String search,
                                         Pageable pageable);

    @Query("""
            SELECT t FROM PspTerminal t
            JOIN FETCH t.provider p
            JOIN FETCH p.businessEntity
            WHERE p.id = :providerId
              AND (:status IS NULL OR t.status = :status)
              AND LOWER(t.name) LIKE :search
            """)
    Page<PspTerminal> findAllByProviderWithFilters(@Param("providerId") UUID providerId,
                                                   @Param("status") PspTerminalStatus status,
                                                   @Param("search") String search,
                                                   Pageable pageable);
}
