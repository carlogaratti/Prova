package com.tetriax.core.security.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class LoginResponse {
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private long expiresIn;
    private UUID userId;
    private UUID tenantId;
    private String tenantCode;
    private String email;
    private String fullName;
    private List<String> roles;
}
