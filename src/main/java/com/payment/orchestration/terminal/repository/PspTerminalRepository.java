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

    @Query("""
            SELECT t FROM PspTerminal t
            JOIN FETCH t.provider p
            WHERE (:providerId IS NULL OR p.id = :providerId)
              AND (:status IS NULL OR t.status = :status)
              AND (:search IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<PspTerminal> findAllWithFilters(@Param("providerId") UUID providerId,
                                         @Param("status") PspTerminalStatus status,
                                         @Param("search") String search,
                                         Pageable pageable);
}
