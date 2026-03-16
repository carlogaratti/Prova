package com.tetriax.core.domain.user;

import com.tetriax.core.domain.user.dto.CreateAdminUserRequest;
import com.tetriax.core.domain.user.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/users")
@Tag(name = "Admin User Management", description = "SUPER_ADMIN — create platform or tenant-admin users")
@PreAuthorize("hasRole('SUPER_ADMIN')")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "List all ADMIN_TENANT users across all tenants")
    public Page<UserResponse> listAdminTenantUsers(@PageableDefault(size = 20) Pageable pageable) {
        return userService.listAdminTenantUsers(pageable);
    }

    @PostMapping
    @Operation(summary = "Create a SUPER_ADMIN or ADMIN_TENANT user")
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateAdminUserRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createAdminUser(req));
    }
}
