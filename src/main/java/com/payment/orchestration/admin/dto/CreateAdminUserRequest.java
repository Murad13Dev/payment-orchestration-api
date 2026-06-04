package com.payment.orchestration.admin.dto;

import com.payment.orchestration.admin.enums.AdminRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateAdminUserRequest(

        @NotBlank
        @Email
        String email,

        @NotBlank
        @Size(min = 2, max = 100)
        String fullName,

        @NotNull
        AdminRole role
) {}
