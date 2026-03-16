package com.tetriax.core.domain.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateAdminUserRequest {

    @NotBlank
    private String email;

    @NotBlank
    private String password;

    private String fullName;

    @NotBlank
    @Pattern(regexp = "SUPER_ADMIN|ADMIN_TENANT", message = "role must be SUPER_ADMIN or ADMIN_TENANT")
    private String role;

    /** Required when role = ADMIN_TENANT */
    private UUID tenantId;
}
