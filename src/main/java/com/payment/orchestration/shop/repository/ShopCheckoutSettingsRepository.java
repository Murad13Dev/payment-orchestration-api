package com.payment.orchestration.shop.repository;

import com.payment.orchestration.shop.entity.ShopCheckoutSettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ShopCheckoutSettingsRepository extends JpaRepository<ShopCheckoutSettings, UUID> {
    Optional<ShopCheckoutSettings> findByShopId(UUID shopId);
}
