package com.payment.orchestration.shop.repository;

import com.payment.orchestration.shop.entity.ShopProcessingSettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ShopProcessingSettingsRepository extends JpaRepository<ShopProcessingSettings, UUID> {
    Optional<ShopProcessingSettings> findByShopId(UUID shopId);
}
