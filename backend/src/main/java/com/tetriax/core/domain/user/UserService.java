package com.tetriax.core.domain.user;

import com.tetriax.core.domain.tenant.Tenant;
import com.tetriax.core.domain.tenant.TenantRepository;
import com.tetriax.core.domain.user.dto.CreateAdminUserRequest;
import com.tetriax.core.domain.user.dto.CreateUserRequest;
import com.tetriax.core.domain.user.dto.UserResponse;
import com.tetriax.core.exception.ConflictException;
import com.tetriax.core.exception.ResourceNotFoundException;
import com.tetriax.core.multitenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;

    private UUID currentTenantId() {
        UUID id = TenantContext.getTenantId();
        if (id == null) throw new IllegalStateException("No tenant in context");
        return id;
    }

    @Transactional
    public UserResponse create(CreateUserRequest req) {
        UUID tenantId = currentTenantId();
        if (userRepository.existsByTenantIdAndEmailIgnoreCaseAndDeletedAtIsNull(tenantId, req.getEmail())) {
            throw new ConflictException("Email already registered in this tenant: " + req.getEmail());
        }
        User user = User.builder()
                .tenantId(tenantId)
                .email(req.getEmail().toLowerCase())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .fullName(req.getFullName())
                .build();
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse createAdminUser(CreateAdminUserRequest req) {
        if ("ADMIN_TENANT".equals(req.getRole())) {
            if (req.getTenantId() == null)
                throw new IllegalArgumentException("tenantId is required for ADMIN_TENANT role");
            tenantRepository.findById(req.getTenantId())
                    .filter(t -> t.getDeletedAt() == null)
                    .orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + req.getTenantId()));
            if (userRepository.existsByTenantIdAndEmailIgnoreCaseAndDeletedAtIsNull(req.getTenantId(), req.getEmail()))
                throw new ConflictException("Email already registered in this tenant: " + req.getEmail());
            User user = User.builder()
                    .tenantId(req.getTenantId())
                    .email(req.getEmail().toLowerCase())
                    .passwordHash(passwordEncoder.encode(req.getPassword()))
                    .fullName(req.getFullName())
                    .tenantRole(TenantRole.ADMIN_TENANT)
                    .build();
            return toResponse(userRepository.save(user));
        } else {
            // SUPER_ADMIN — platform user
            if (userRepository.findByEmailIgnoreCaseAndTenantIdIsNullAndDeletedAtIsNull(req.getEmail()).isPresent())
                throw new ConflictException("Platform user already exists: " + req.getEmail());
            User user = User.builder()
                    .tenantId(null)
                    .email(req.getEmail())
                    .passwordHash(passwordEncoder.encode(req.getPassword()))
                    .fullName(req.getFullName())
                    .platformRole(PlatformRole.SUPER_ADMIN)
                    .build();
            return toResponse(userRepository.save(user));
        }
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> listPlatformUsers(Pageable pageable) {
        return userRepository.findByTenantIdIsNullAndDeletedAtIsNull(pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> listAdminTenantUsers(Pageable pageable) {
        Page<User> page = userRepository.findByTenantRoleAndDeletedAtIsNull(TenantRole.ADMIN_TENANT, pageable);
        // Batch-load tenant codes to avoid N+1
        Map<UUID, String> tenantCodes = tenantRepository.findAllById(
                page.getContent().stream()
                    .map(User::getTenantId)
                    .filter(id -> id != null)
                    .collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(Tenant::getId, Tenant::getCode));

        return page.map(u -> toResponse(u).toBuilder()
                .tenantCode(tenantCodes.get(u.getTenantId()))
                .build());
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> list(Pageable pageable) {
        return userRepository.findByTenantIdAndActiveIsTrueAndDeletedAtIsNull(currentTenantId(), pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public UserResponse getById(UUID id) {
        UUID tenantId = currentTenantId();
        return userRepository.findById(id)
                .filter(u -> tenantId.equals(u.getTenantId()) && u.getDeletedAt() == null)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    @Transactional
    public void assignRole(UUID userId, UUID siteId, UserSiteRole.SiteRole role) {
        UUID tenantId = currentTenantId();
        User user = userRepository.findById(userId)
                .filter(u -> tenantId.equals(u.getTenantId()))
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        boolean exists = user.getSiteRoles().stream()
                .anyMatch(r -> r.getSiteId().equals(siteId) && r.getRole() == role);
        if (!exists) {
            user.getSiteRoles().add(UserSiteRole.builder()
                    .user(user).siteId(siteId).role(role).build());
            userRepository.save(user);
        }
    }

    @Transactional
    public void revokeRole(UUID userId, UUID siteId, UserSiteRole.SiteRole role) {
        UUID tenantId = currentTenantId();
        User user = userRepository.findById(userId)
                .filter(u -> tenantId.equals(u.getTenantId()))
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        user.getSiteRoles().removeIf(r -> r.getSiteId().equals(siteId) && r.getRole() == role);
        userRepository.save(user);
    }

    @Transactional
    public void softDelete(UUID id) {
        UUID tenantId = currentTenantId();
        User user = userRepository.findById(id)
                .filter(u -> tenantId.equals(u.getTenantId()))
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        user.setDeletedAt(Instant.now());
        userRepository.save(user);
    }

    private UserResponse toResponse(User u) {
        List<UserResponse.SiteRoleDto> roles = u.getSiteRoles().stream()
                .map(r -> UserResponse.SiteRoleDto.builder()
                        .siteId(r.getSiteId())
                        .role(r.getRole())
                        .grantedAt(r.getGrantedAt())
                        .build())
                .toList();
        return UserResponse.builder()
                .id(u.getId())
                .tenantId(u.getTenantId())
                .platformRole(u.getPlatformRole())
                .tenantRole(u.getTenantRole())
                .email(u.getEmail())
                .fullName(u.getFullName())
                .active(u.isActive())
                .emailVerified(u.isEmailVerified())
                .lastLoginAt(u.getLastLoginAt())
                .siteRoles(roles)
                .createdAt(u.getCreatedAt())
                .build();
    }
}
