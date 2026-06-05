package com.payment.orchestration.admin.dto;

import com.payment.orchestration.admin.enums.Permission;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class UpdatePermissionsRequest {

    @NotNull
    private List<Permission> customPermissions;
}
