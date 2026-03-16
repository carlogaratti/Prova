package com.tetriax.core.domain.tenant.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class TenantResponse {
    private UUID id;
    private String code;
    private String name;
    private String legalName;
    private String countryCode;
    private String locale;
    private Instant createdAt;
    private Instant updatedAt;
}
