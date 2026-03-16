package com.tetriax.core.domain.user.dto;

import com.tetriax.core.domain.user.PlatformRole;
import com.tetriax.core.domain.user.TenantRole;
import com.tetriax.core.domain.user.UserSiteRole;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder(toBuilder = true)
public class UserResponse {
    private UUID id;
    private UUID tenantId;            // null for platform users
    private String tenantCode;        // populated for ADMIN_TENANT users
    private PlatformRole platformRole;
    private TenantRole tenantRole;
    private String email;
    private String fullName;
    private boolean active;
    private boolean emailVerified;
    private Instant lastLoginAt;
    private List<SiteRoleDto> siteRoles;
    private Instant createdAt;

    @Data
    @Builder
    public static class SiteRoleDto {
        private UUID siteId;
        private UserSiteRole.SiteRole role;
        private Instant grantedAt;
    }
}
