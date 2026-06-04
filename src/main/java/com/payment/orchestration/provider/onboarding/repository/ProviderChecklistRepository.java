package com.payment.orchestration.provider.onboarding.repository;

import com.payment.orchestration.provider.onboarding.entity.ProviderChecklist;
import com.payment.orchestration.provider.onboarding.enums.ProviderChecklistItem;
import com.payment.orchestration.provider.onboarding.enums.ProviderChecklistStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProviderChecklistRepository extends JpaRepository<ProviderChecklist, UUID> {

    List<ProviderChecklist> findByProviderIdOrderByChecklistItemAsc(UUID providerId);

    Optional<ProviderChecklist> findByProviderIdAndChecklistItem(
            UUID providerId, ProviderChecklistItem item);

    long countByProviderIdAndStatusIn(UUID providerId, List<ProviderChecklistStatus> statuses);

    boolean existsByProviderId(UUID providerId);
}
