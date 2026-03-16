package com.tetriax.core.domain.user;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Maps a user to a role on a specific site.
 * A user can have different roles on different sites within the same tenant.
 *
 * Roles: SUPER_ADMIN | ADMIN | MANAGER | EDITOR | VIEWER
 */
@Entity
@Table(name = "user_site_roles",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_user_site_role",
                columnNames = {"user_id", "site_id", "role"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSiteRole {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "site_id", nullable = false)
    private UUID siteId;

    @Column(name = "role", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private SiteRole role;

    @Column(name = "granted_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant grantedAt = Instant.now();

    public enum SiteRole {
        ADMIN, MANAGER, EDITOR, VIEWER
    }
}
