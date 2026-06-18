package com.payment.orchestration.dashboard.repository;

import com.payment.orchestration.dashboard.entity.DashboardLayout;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DashboardLayoutRepository extends JpaRepository<DashboardLayout, UUID> {
    Optional<DashboardLayout> findByAdminUserId(UUID adminUserId);
    void deleteByAdminUserId(UUID adminUserId);
}
