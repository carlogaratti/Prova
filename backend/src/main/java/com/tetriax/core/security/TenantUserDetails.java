package com.tetriax.core.security;

import com.tetriax.core.domain.user.User;
import com.tetriax.core.domain.user.UserSiteRole;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
public class TenantUserDetails implements UserDetails {

    private final UUID userId;
    private final String email;
    private final String passwordHash;
    private final UUID tenantId; // null for platform users
    private final Set<GrantedAuthority> authorities;
    private final boolean active;

    public TenantUserDetails(User user) {
        this.userId       = user.getId();
        this.email        = user.getEmail();
        this.passwordHash = user.getPasswordHash();
        this.tenantId     = user.getTenantId();
        this.active       = user.isActive();

        Set<GrantedAuthority> auths = new HashSet<>();
        // Platform role (SUPER_ADMIN)
        if (user.getPlatformRole() != null) {
            auths.add(new SimpleGrantedAuthority("ROLE_" + user.getPlatformRole().name()));
        }
        // Tenant-level role (ADMIN_TENANT)
        if (user.getTenantRole() != null) {
            auths.add(new SimpleGrantedAuthority("ROLE_" + user.getTenantRole().name()));
        }
        // Site-scoped roles
        user.getSiteRoles().stream()
                .map(UserSiteRole::getRole)
                .map(r -> new SimpleGrantedAuthority("ROLE_" + r.name()))
                .forEach(auths::add);
        this.authorities = auths;
    }

    @Override public String getUsername()  { return email; }
    @Override public String getPassword()  { return passwordHash; }
    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }
    @Override public boolean isAccountNonExpired()   { return true; }
    @Override public boolean isAccountNonLocked()    { return active; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled()             { return active; }
}
