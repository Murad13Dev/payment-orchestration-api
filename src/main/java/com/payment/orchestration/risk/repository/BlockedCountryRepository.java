package com.payment.orchestration.risk.repository;

import com.payment.orchestration.risk.entity.BlockedCountry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BlockedCountryRepository extends JpaRepository<BlockedCountry, UUID> {

    boolean existsByCountryCode(String countryCode);
}
