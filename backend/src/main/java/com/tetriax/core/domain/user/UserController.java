package com.tetriax.core.domain.user;

import com.tetriax.core.domain.user.dto.CreateUserRequest;
import com.tetriax.core.domain.user.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users")
@Tag(name = "Users", description = "Manage users within the current tenant")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/platform")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "List all platform users (SUPER_ADMIN only)")
    public Page<UserResponse> listPlatformUsers(@PageableDefault(size = 20) Pageable pageable) {
        return userService.listPlatformUsers(pageable);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN_TENANT','SUPER_ADMIN')")
    @Operation(summary = "Create user in current tenant")
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.create(req));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN_TENANT','SUPER_ADMIN')")
    @Operation(summary = "List active users in current tenant")
    public Page<UserResponse> list(@PageableDefault(size = 20) Pageable pageable) {
        return userService.list(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID")
    public UserResponse getById(@PathVariable UUID id) {
        return userService.getById(id);
    }

    @PostMapping("/{userId}/roles")
    @PreAuthorize("hasAnyRole('ADMIN_TENANT','SUPER_ADMIN')")
    @Operation(summary = "Assign a role to a user on a site")
    public ResponseEntity<Void> assignRole(@PathVariable UUID userId,
                                           @Valid @RequestBody RoleRequest req) {
        userService.assignRole(userId, req.getSiteId(), req.getRole());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{userId}/roles")
    @PreAuthorize("hasAnyRole('ADMIN_TENANT','SUPER_ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Revoke a role from a user on a site")
    public void revokeRole(@PathVariable UUID userId,
                           @Valid @RequestBody RoleRequest req) {
        userService.revokeRole(userId, req.getSiteId(), req.getRole());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN_TENANT','SUPER_ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft-delete user")
    public void delete(@PathVariable UUID id) {
        userService.softDelete(id);
    }

    @Data
    public static class RoleRequest {
        private UUID siteId;
        private UserSiteRole.SiteRole role;
    }
}
