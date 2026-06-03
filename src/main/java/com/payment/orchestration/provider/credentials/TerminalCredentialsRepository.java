package com.payment.orchestration.provider.credentials;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TerminalCredentialsRepository extends JpaRepository<TerminalCredentials, UUID> {

    @Query("""
            SELECT c FROM TerminalCredentials c
            WHERE c.terminal.id = :terminalId
              AND c.environment = :environment
              AND c.status = com.payment.orchestration.provider.credentials.CredentialStatus.ACTIVE
            """)
    Optional<TerminalCredentials> findActive(@Param("terminalId") UUID terminalId,
                                             @Param("environment") CredentialEnvironment environment);

    List<TerminalCredentials> findByTerminalIdOrderByCreatedAtDesc(UUID terminalId);
}
