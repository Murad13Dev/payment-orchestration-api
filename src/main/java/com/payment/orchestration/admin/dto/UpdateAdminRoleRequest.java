package com.payment.orchestration.admin.dto;

import com.payment.orchestration.admin.enums.AdminRole;
import jakarta.validation.constraints.NotNull;

public record UpdateAdminRoleRequest(@NotNull AdminRole role) {}
