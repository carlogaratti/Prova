package com.tetriax.core.domain.site.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class SiteResponse {
    private UUID id;
    private UUID tenantId;
    private String tenantCode;
    private String tenantName;
    private String code;
    private String name;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String postalCode;
    private String countryCode;
    private Instant createdAt;
    private Instant updatedAt;
}
