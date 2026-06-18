package com.payment.orchestration.connector.repository;

import com.payment.orchestration.connector.entity.ShopConnector;
import com.payment.orchestration.connector.enums.ConnectorStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShopConnectorRepository extends JpaRepository<ShopConnector, UUID> {

    @Query("""
            SELECT c FROM ShopConnector c
            JOIN FETCH c.shop s
            JOIN FETCH c.pspTerminal t
            JOIN FETCH t.provider p
            JOIN FETCH p.businessEntity
            JOIN FETCH s.merchant m
            JOIN FETCH m.businessEntity
            WHERE (:status IS NULL OR c.status = :status)
            """)
    Page<ShopConnector> findAllWithFilters(@Param("status") ConnectorStatus status,
                                           Pageable pageable);

    @Query("""
            SELECT c FROM ShopConnector c
            JOIN FETCH c.shop s
            JOIN FETCH c.pspTerminal t
            JOIN FETCH t.provider p
            JOIN FETCH p.businessEntity
            JOIN FETCH s.merchant m
            JOIN FETCH m.businessEntity
            WHERE s.id = :shopId
              AND (:status IS NULL OR c.status = :status)
            """)
    Page<ShopConnector> findAllByShopWithFilters(@Param("shopId") UUID shopId,
                                                  @Param("status") ConnectorStatus status,
                                                  Pageable pageable);

    @Query("""
            SELECT c FROM ShopConnector c
            JOIN FETCH c.shop s
            JOIN FETCH c.pspTerminal t
            JOIN FETCH t.provider p
            JOIN FETCH p.businessEntity
            JOIN FETCH s.merchant m
            JOIN FETCH m.businessEntity
            WHERE t.id = :terminalId
              AND (:status IS NULL OR c.status = :status)
            """)
    Page<ShopConnector> findAllByTerminalWithFilters(@Param("terminalId") UUID terminalId,
                                                      @Param("status") ConnectorStatus status,
                                                      Pageable pageable);

    @Query("""
            SELECT c FROM ShopConnector c
            LEFT JOIN FETCH c.filters
            JOIN FETCH c.shop s
            JOIN FETCH c.pspTerminal t
            JOIN FETCH t.provider p
            JOIN FETCH p.businessEntity
            JOIN FETCH s.merchant m
            JOIN FETCH m.businessEntity
            WHERE c.id = :id
            """)
    Optional<ShopConnector> findByIdWithFilters(@Param("id") UUID id);

    @Query("""
            SELECT COUNT(c) FROM ShopConnector c
            WHERE c.status = com.payment.orchestration.connector.enums.ConnectorStatus.ACTIVE
              AND c.pspTerminal.status = com.payment.orchestration.terminal.enums.PspTerminalStatus.DISABLED
            """)
    long countActiveConnectorsWithDisabledTerminal();

    /**
     * Loads all ACTIVE connectors for a shop with their filters and terminal eagerly.
     * Used exclusively by the routing engine to avoid N+1 queries during filter evaluation.
     */
    @Query("""
            SELECT DISTINCT c FROM ShopConnector c
            LEFT JOIN FETCH c.filters
            JOIN FETCH c.pspTerminal t
            JOIN FETCH t.provider p
            WHERE c.shop.id = :shopId
              AND c.status = com.payment.orchestration.connector.enums.ConnectorStatus.ACTIVE
            """)
    List<ShopConnector> findActiveByShopWithFilters(@Param("shopId") UUID shopId);
}
