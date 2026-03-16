package com.tetriax.core.domain.customer.dto;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Builder(toBuilder = true)
public class CustomerResponse {
    private UUID id;
    private UUID tenantId;
    private String code;
    private String name;
    private String address;
    private JsonNode contacts;
    private String customerType;
    private Instant createdAt;
    private Instant updatedAt;
    private Map<String, String> customAttributes;
}
