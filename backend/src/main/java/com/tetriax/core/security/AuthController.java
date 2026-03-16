package com.tetriax.core.security;

import com.tetriax.core.config.AppProperties;
import com.tetriax.core.domain.user.UserRepository;
import com.tetriax.core.domain.tenant.TenantRepository;
import com.tetriax.core.multitenancy.TenantContext;
import com.tetriax.core.security.dto.LoginRequest;
import com.tetriax.core.security.dto.LoginResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TenantUserDetailsService userDetailsService;
    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final AppProperties appProperties;

    @PostMapping("/login")
    @Operation(summary = "Login. Requires X-Tenant-Code header.")
    @Transactional
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));

        TenantUserDetails userDetails = (TenantUserDetails) auth.getPrincipal();

        // Update last login
        if (userDetails.getTenantId() != null) {
            userRepository.findByTenantIdAndEmailIgnoreCaseAndDeletedAtIsNull(
                    userDetails.getTenantId(), req.getEmail())
                    .ifPresent(u -> { u.setLastLoginAt(Instant.now()); userRepository.save(u); });
        } else {
            userRepository.findByEmailIgnoreCaseAndTenantIdIsNullAndDeletedAtIsNull(req.getEmail())
                    .ifPresent(u -> { u.setLastLoginAt(Instant.now()); userRepository.save(u); });
        }

        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).toList();

        String tenantCode = userDetails.getTenantId() != null
                ? tenantRepository.findById(userDetails.getTenantId()).map(t -> t.getCode()).orElse(null)
                : null;

        return ResponseEntity.ok(LoginResponse.builder()
                .accessToken(jwtService.generateAccessToken(userDetails))
                .refreshToken(jwtService.generateRefreshToken(userDetails))
                .tokenType("Bearer")
                .expiresIn(appProperties.getJwt().getAccessTokenExpiryMs() / 1000)
                .userId(userDetails.getUserId())
                .tenantId(userDetails.getTenantId())
                .tenantCode(tenantCode)
                .email(userDetails.getUsername())
                .roles(roles)
                .build());
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token")
    public ResponseEntity<LoginResponse> refresh(
            @RequestHeader("X-Refresh-Token") String refreshToken) {

        if (!jwtService.validateToken(refreshToken)) {
            return ResponseEntity.status(401).build();
        }

        UUID tenantId = jwtService.extractTenantId(refreshToken); // null for platform users
        TenantContext.setTenantId(tenantId);

        TenantUserDetails userDetails =
                (TenantUserDetails) userDetailsService.loadUserByUsername(
                        jwtService.extractUsername(refreshToken));

        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).toList();

        String tenantCode = tenantId != null
                ? tenantRepository.findById(tenantId).map(t -> t.getCode()).orElse(null)
                : null;

        return ResponseEntity.ok(LoginResponse.builder()
                .accessToken(jwtService.generateAccessToken(userDetails))
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(appProperties.getJwt().getAccessTokenExpiryMs() / 1000)
                .userId(userDetails.getUserId())
                .tenantId(userDetails.getTenantId())
                .tenantCode(tenantCode)
                .email(userDetails.getUsername())
                .roles(roles)
                .build());
    }

    @GetMapping("/me")
    @Operation(summary = "Current user info")
    public ResponseEntity<LoginResponse> me(Authentication authentication) {
        if (authentication == null) return ResponseEntity.status(401).build();
        TenantUserDetails ud = (TenantUserDetails) authentication.getPrincipal();
        List<String> roles = ud.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        String tenantCode = ud.getTenantId() != null
                ? tenantRepository.findById(ud.getTenantId()).map(t -> t.getCode()).orElse(null)
                : null;
        return ResponseEntity.ok(LoginResponse.builder()
                .userId(ud.getUserId())
                .tenantId(ud.getTenantId())
                .tenantCode(tenantCode)
                .email(ud.getUsername())
                .roles(roles)
                .build());
    }
}
