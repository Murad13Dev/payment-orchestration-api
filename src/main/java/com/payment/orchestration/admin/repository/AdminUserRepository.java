package com.payment.orchestration.admin.repository;

import com.payment.orchestration.admin.entity.AdminUser;
import com.payment.orchestration.admin.enums.AdminRole;
import com.payment.orchestration.admin.enums.AdminStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AdminUserRepository extends JpaRepository<AdminUser, UUID> {
    Optional<AdminUser> findByEmail(String email);
    boolean existsByEmail(String email);
    long countByRoleAndStatus(AdminRole role, AdminStatus status);
    Page<AdminUser> findByStatus(AdminStatus status, Pageable pageable);
}
